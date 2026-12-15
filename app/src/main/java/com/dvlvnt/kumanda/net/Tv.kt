package com.dvlvnt.kumanda.net

import com.dvlvnt.kumanda.L
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.wifi.WifiManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.URLDecoder
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

enum class St { IDLE, CONNECTING, PROMPT, READY, FAIL }
enum class TvBrand { LG, BEKO }

data class Found(val ip: String, val name: String, val brand: TvBrand = TvBrand.LG, val port: Int = 0)
data class SavedTv(
    val id: String,
    val ip: String,
    val name: String,
    val brand: TvBrand = TvBrand.LG,
    val port: Int = Beko.DEFAULT_PORT,
    val key: String? = null,
    val pin: String? = null,
    val mac: String? = null,
    val plain: Boolean = false,
)
data class AppItem(val id: String, val title: String, val icon: String?)
data class Channel(val id: String, val number: String, val name: String)
data class Input(val id: String, val label: String, val connected: Boolean)

/** Bir metnin televizyonda ne yapacağı: site, YouTube videosu ya da arama. */
sealed interface Target {
    val url: String
    data class Site(override val url: String, val host: String) : Target
    data class Video(override val url: String, val id: String) : Target
    data class Search(override val url: String, val query: String) : Target
    data class Netflix(override val url: String, val path: String) : Target
}

/**
 * LG webOS televizyonla yerel ağ üzerinden konuşur (SSAP protokolü).
 * Bağlantı yalnızca evdeki Wi-Fi içinde kalır; internete hiçbir şey gitmez.
 */
object Tv {
    val state = MutableStateFlow(St.IDLE)
    val error = MutableStateFlow<String?>(null)
    val volume = MutableStateFlow(-1)
    val muted = MutableStateFlow(false)
    val apps = MutableStateFlow<List<AppItem>>(emptyList())
    val foreground = MutableStateFlow("")
    val channel = MutableStateFlow<Channel?>(null)
    /** Ekranın üstünde kısa süre görünen bilgi. */
    val note = MutableStateFlow<Pair<Long, String>?>(null)
    val recent = MutableStateFlow<List<String>>(emptyList())
    val saved = MutableStateFlow<List<SavedTv>>(emptyList())
    val activeBrand = MutableStateFlow(TvBrand.LG)
    val activeName = MutableStateFlow("")
    val addingNew = MutableStateFlow(false)
    val favorites = MutableStateFlow<List<Channel>>(emptyList())

    fun say(msg: String) { note.value = System.currentTimeMillis() to msg }

    // ---------------- önceki yer (kanal ya da uygulama) ----------------
    const val LIVE = "com.webos.app.livetv"
    data class Place(val app: String, val ch: Channel?)
    private var here: Place? = null
    /** "Önceki" tuşunun döneceği yer. */
    val previous = MutableStateFlow<Place?>(null)
    private val ignore = setOf("", "com.webos.app.home", "com.webos.surfacemanager", "com.webos.app.homeconnect", "com.webos.app.voice")

    private fun track() {
        val app = foreground.value
        if (app in ignore || app.contains("launcher", true)) return
        val now = if (app == LIVE) Place(LIVE, channel.value) else Place(app, null)
        val cur = here
        if (cur == null) { here = now; return }
        if (cur.app == LIVE && now.app == LIVE) {
            if (cur.ch == null || now.ch == null) { here = now; return } // kanal bilgisi henüz gelmedi
            if (cur.ch.id == now.ch.id) return
        } else if (cur.app == now.app) return
        previous.value = cur
        here = now
    }

    fun placeName(pl: Place?): String? = when {
        pl == null -> null
        pl.app == LIVE -> pl.ch?.let { listOf(it.number, it.name).filter { s -> s.isNotBlank() }.joinToString(" ") } ?: L("Televizyon", "TV", "Telewizja")
        else -> apps.value.firstOrNull { it.id == pl.app }?.title ?: pl.app.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }

    /** Bir önceki kanala ya da uygulamaya döner; tekrar basınca geri gelir. */
    fun goPrevious() {
        val pl = previous.value ?: run { say(L("Henüz önceki bir yer yok", "Nothing to go back to yet", "Nie ma jeszcze poprzedniego miejsca")); return }
        say(L("Dönülüyor: ", "Back to: ", "Powrót do: ") + (placeName(pl) ?: ""))
        scope.launch {
            if (isBeko) {
                pl.ch?.let { openChannel(it) }
                return@launch
            }
            if (pl.app == LIVE) {
                if (foreground.value != LIVE) { fire("ssap://system.launcher/launch", JSONObject().put("id", LIVE)); delay(900) }
                pl.ch?.let { openChannel(it) }
            } else fire("ssap://system.launcher/launch", JSONObject().put("id", pl.app))
        }
    }

    private lateinit var p: SharedPreferences
    private lateinit var pairing: String
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var ws: WebSocket? = null
    private var pointer: WebSocket? = null
    private var regId = ""
    private val ids = AtomicInteger(1)
    private val pending = ConcurrentHashMap<String, CompletableDeferred<JSONObject?>>()
    private val subs = ConcurrentHashMap<String, (JSONObject) -> Unit>()
    private var gen = 0
    private var retry: Job? = null

    // LG'nin bütün televizyonlarda kullandığı sertifikalar (lgtv2 projesinden)
    private val LG_FP = setOf(
        "E2BD6464D3F51C1B95B7697D9D6773C33D9412EBA0299C568C34937D3FE68AA0",
        "11C5B1C5907750ABB9DA2A6665CCCE2BB288A583F45A3339E71F87BF2F808552",
    )

    val ip: String? get() = p.getString("ip", null)
    val name: String get() = p.getString("name", L("Televizyon", "TV", "Telewizor"))!!
    val brand: TvBrand get() = if (::p.isInitialized && p.getString("brand", "LG") == "BEKO") TvBrand.BEKO else TvBrand.LG
    val isBeko: Boolean get() = brand == TvBrand.BEKO
    val port: Int get() = if (::p.isInitialized) p.getInt("port", Beko.DEFAULT_PORT) else Beko.DEFAULT_PORT
    val paired: Boolean get() = if (isBeko) ip != null else p.getString("key", null) != null

    // ---------------- ayar şifresi ----------------
    val hasPin: Boolean get() = p.getString("pin_h", null) != null

    private fun hashPin(pin: String, salt: String) =
        MessageDigest.getInstance("SHA-256").digest("$salt:$pin".toByteArray()).joinToString("") { "%02x".format(it) }

    fun setPin(pin: String) {
        val salt = java.util.UUID.randomUUID().toString()
        p.edit().putString("pin_s", salt).putString("pin_h", hashPin(pin, salt)).putInt("pin_bad", 0).putLong("pin_lock", 0).apply()
    }

    /** Kalan bekleme süresi (ms); 0 ise denenebilir. */
    fun pinWait(): Long = (p.getLong("pin_lock", 0) - System.currentTimeMillis()).coerceAtLeast(0)

    fun checkPin(pin: String): Boolean {
        if (pinWait() > 0) return false
        val ok = hashPin(pin, p.getString("pin_s", "")!!) == p.getString("pin_h", null)
        if (ok) p.edit().putInt("pin_bad", 0).apply()
        else {
            val bad = p.getInt("pin_bad", 0) + 1
            // 5 yanlıştan sonra 30 sn, sonra her yanlışta katlanarak bekletir
            val lock = if (bad >= 5) 30_000L shl (bad - 5).coerceAtMost(5) else 0L
            p.edit().putInt("pin_bad", bad).putLong("pin_lock", if (lock > 0) System.currentTimeMillis() + lock else 0).apply()
        }
        return ok
    }

    /** Açılış ekranı: 0 Dokunmatik, 1 Yön tuşları, 2 Rakamlar ve kanal, 3 Uygulamalar. */
    var start: Int
        get() = p.getInt("start", 2)
        set(v) = p.edit().putInt("start", v).apply()

    private var appCtx: Context? = null
    fun init(c: Context) {
        appCtx = c.applicationContext
        if (::p.isInitialized) return
        p = c.getSharedPreferences("tv", Context.MODE_PRIVATE)
        pairing = c.assets.open("pairing.json").bufferedReader().use { it.readText() }
        recent.value = p.getString("recent", "")!!.split('\n').filter { it.isNotBlank() }
        iconDir = java.io.File(c.cacheDir, "icons").apply { mkdirs() }
        // son bilinen uygulama listesi: sekme beklemeden dolu açılır
        runCatching {
            val a = JSONArray(p.getString("apps", "[]"))
            apps.value = (0 until a.length()).map { a.getJSONObject(it) }.map { AppItem(it.getString("id"), it.getString("title"), it.optString("icon").ifBlank { null }) }
        }
        loadSavedTvs()
        activeBrand.value = brand
        activeName.value = name
        loadFavorites()
        scope.launch { apps.value.forEach { a -> a.icon?.let { icon(it) } } }
    }

    // ---------------- kayıtlı televizyonlar ----------------

    private fun tvId(b: TvBrand, host: String) = "${b.name}:$host"

    private fun loadSavedTvs() {
        val list = runCatching {
            val a = JSONArray(p.getString("saved_tvs", "[]"))
            (0 until a.length()).map { a.getJSONObject(it) }.map { o ->
                val b = if (o.optString("brand") == "BEKO") TvBrand.BEKO else TvBrand.LG
                val host = o.getString("ip")
                SavedTv(
                    id = o.optString("id").ifBlank { tvId(b, host) },
                    ip = host,
                    name = o.optString("name").ifBlank { if (b == TvBrand.BEKO) "Beko TV" else "LG TV" },
                    brand = b,
                    port = o.optInt("port", Beko.DEFAULT_PORT),
                    key = o.optString("key").ifBlank { null },
                    pin = o.optString("pin").ifBlank { null },
                    mac = o.optString("mac").ifBlank { null },
                    plain = o.optBoolean("plain", false),
                )
            }
        }.getOrDefault(emptyList())
        if (list.isNotEmpty()) {
            saved.value = list
        } else if (ip != null) {
            syncCurrentToSaved()
        }
    }

    private fun persistSaved(list: List<SavedTv>) {
        saved.value = list
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("ip", t.ip)
                    .put("name", t.name)
                    .put("brand", t.brand.name)
                    .put("port", t.port)
                    .put("key", t.key ?: "")
                    .put("pin", t.pin ?: "")
                    .put("mac", t.mac ?: "")
                    .put("plain", t.plain),
            )
        }
        p.edit().putString("saved_tvs", arr.toString()).apply()
    }

    private fun syncCurrentToSaved() {
        val host = ip ?: return
        val cur = SavedTv(
            id = tvId(brand, host),
            ip = host,
            name = name,
            brand = brand,
            port = port,
            key = p.getString("key", null),
            pin = p.getString("pin", null),
            mac = p.getString("mac", null),
            plain = p.getBoolean("plain", false),
        )
        val updated = saved.value.filterNot { it.id == cur.id || (it.ip == cur.ip && it.brand == cur.brand) } + cur
        persistSaved(updated)
    }

    fun startAddTv() { addingNew.value = true }
    fun cancelAddTv() { addingNew.value = false }

    fun switchTo(tv: SavedTv) {
        addingNew.value = false
        p.edit()
            .putString("ip", tv.ip)
            .putString("name", tv.name)
            .putString("brand", tv.brand.name)
            .putInt("port", tv.port)
            .putBoolean("plain", tv.plain)
            .apply {
                if (tv.key != null) putString("key", tv.key) else remove("key")
                if (tv.pin != null) putString("pin", tv.pin) else remove("pin")
                if (tv.mac != null) putString("mac", tv.mac) else remove("mac")
            }
            .apply()
        activeBrand.value = tv.brand
        activeName.value = tv.name
        channelList.value = emptyList()
        channelsAt = 0L
        previous.value = null
        here = null
        loadFavorites()
        connect()
    }

    fun removeSaved(id: String) {
        val rem = saved.value.filterNot { it.id == id }
        persistSaved(rem)
        p.edit().remove("fav_$id").apply()
        val curId = ip?.let { tvId(brand, it) }
        if (id == curId) {
            val next = rem.firstOrNull()
            if (next != null) switchTo(next) else forget()
        }
    }

    // ---------------- favori kanallar ----------------

    private fun favKey(): String = "fav_${ip?.let { tvId(brand, it) } ?: "none"}"

    private fun loadFavorites() {
        favorites.value = runCatching {
            val a = JSONArray(p.getString(favKey(), "[]"))
            (0 until a.length()).map { a.getJSONObject(it) }
                .map { Channel(it.getString("id"), it.getString("num"), it.getString("name")) }
        }.getOrDefault(emptyList())
    }

    fun isFavorite(c: Channel): Boolean =
        favorites.value.any { it.id == c.id || (c.number.isNotBlank() && it.number == c.number) }

    fun toggleFavorite(c: Channel) {
        val cur = favorites.value
        val next = if (isFavorite(c)) cur.filterNot { it.id == c.id || (c.number.isNotBlank() && it.number == c.number) } else cur + c
        favorites.value = next
        val arr = JSONArray()
        next.forEach { arr.put(JSONObject().put("id", it.id).put("num", it.number).put("name", it.name)) }
        p.edit().putString(favKey(), arr.toString()).apply()
    }

    /** LG sertifikası ya da ilk görülen sertifika (sonra hep o) kabul edilir. */
    private val trust = object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
            if (chain.isNullOrEmpty()) throw CertificateException("sertifika yok")
            val fps = chain.map { fp(it) }
            if (fps.any { it in LG_FP }) return
            val pin = p.getString("pin", null)
            if (pin == null) { p.edit().putString("pin", fps[0]).apply(); return }
            if (pin != fps[0]) throw CertificateException("televizyonun sertifikası değişmiş")
        }
    }

    private fun fp(c: X509Certificate) =
        MessageDigest.getInstance("SHA-256").digest(c.encoded).joinToString("") { "%02X".format(it) }

    val http: OkHttpClient by lazy {
        val ssl = SSLContext.getInstance("TLS").apply { init(null, arrayOf(trust), null) }
        OkHttpClient.Builder()
            .sslSocketFactory(ssl.socketFactory, trust)
            .hostnameVerifier { _, _ -> true }
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.SECONDS)
            .pingInterval(10, TimeUnit.SECONDS)
            .build()
    }

    // ---------------- bağlantı ----------------

    fun forget() {
        close()
        addingNew.value = false
        val keep = p.all.filterKeys { it == "start" || it.startsWith("pin_") || it == "lang" }
        p.edit().clear().apply()
        p.edit().apply {
            keep.forEach { (k, v) -> when (v) { is Int -> putInt(k, v); is Long -> putLong(k, v); is String -> putString(k, v) } }
        }.apply()
        saved.value = emptyList()
        favorites.value = emptyList()
        activeBrand.value = TvBrand.LG
        activeName.value = ""
        state.value = St.IDLE
    }

    fun connect(target: Found? = null) {
        if (target != null) {
            addingNew.value = false
            val existing = saved.value.firstOrNull { it.ip == target.ip && it.brand == target.brand }
            if (existing != null) {
                switchTo(existing.copy(name = target.name))
                return
            }
            if (target.ip != ip || target.brand != brand) p.edit().remove("key").remove("pin").remove("mac").apply()
            p.edit()
                .putString("ip", target.ip)
                .putString("name", target.name)
                .putString("brand", target.brand.name)
                .putInt("port", if (target.port > 0) target.port else Beko.DEFAULT_PORT)
                .apply()
            activeBrand.value = target.brand
            activeName.value = target.name
            channelList.value = emptyList()
            channelsAt = 0L
            previous.value = null
            here = null
            loadFavorites()
        }
        val host = ip ?: return
        close()
        val my = ++gen
        state.value = St.CONNECTING
        error.value = null
        if (isBeko) {
            connectBeko(host, port, my)
            return
        }
        val order = if (p.getBoolean("plain", false)) listOf("ws://$host:3000", "wss://$host:3001") else listOf("wss://$host:3001", "ws://$host:3000")
        open(order, 0, my)
    }

    private fun connectBeko(host: String, port: Int, my: Int) {
        scope.launch {
            val ok = Beko.probe(host, port)
            if (my != gen) return@launch
            if (!ok) {
                lost(my, null)
                return@launch
            }
            syncCurrentToSaved()
            volume.value = -1
            muted.value = false
            foreground.value = LIVE
            state.value = St.READY
            error.value = null
            channels(force = true)
            refreshChannel()
            while (my == gen && state.value == St.READY) {
                delay(15_000)
                if (my != gen || state.value != St.READY) break
                refreshChannel()
            }
        }
    }

    /** Uygulama öne gelince bağlı değilse yeniden dener. */
    fun ensure() {
        if (ip != null && (state.value == St.IDLE || state.value == St.FAIL)) connect()
    }

    private fun open(urls: List<String>, i: Int, my: Int) {
        if (my != gen) return
        val url = urls[i]
        ws = http.newWebSocket(Request.Builder().url(url).build(), object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (my != gen) { webSocket.close(1000, null); return }
                p.edit().putBoolean("plain", url.startsWith("ws://")).apply()
                register(signed = true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (my == gen) runCatching { handle(JSONObject(text)) }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (my != gen) return
                if (state.value == St.CONNECTING && i + 1 < urls.size) { open(urls, i + 1, my); return }
                lost(my, if (t.message?.contains("sertifika") == true) t.message else null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (my == gen) lost(my, null)
            }
        })
    }

    private fun lost(my: Int, msg: String?) {
        val wasReady = state.value == St.READY
        pointer?.cancel(); pointer = null
        pending.values.forEach { it.complete(null) }; pending.clear()
        state.value = St.FAIL
        error.value = msg ?: L("Televizyona ulaşılamadı. Açık mı, aynı Wi-Fi'de mi?", "Can't reach the TV. Is it on and on the same Wi-Fi?", "Brak połączenia z telewizorem. Czy jest włączony i w tej samej sieci Wi-Fi?")
        if (wasReady || visible) keepTrying(my)
    }

    /** Uygulama ekrandayken bağlantı kopunca vazgeçmeden yeniden dener (aralık giderek uzar). */
    @Volatile var visible = false
    private fun keepTrying(my: Int) {
        retry?.cancel()
        retry = scope.launch {
            var wait = 1500L
            var tries = 0
            while (true) {
                delay(wait)
                if (state.value == St.READY || !visible) return@launch
                // modem televizyona yeni adres vermiş olabilir: ağda arayıp adresi güncelle (eşleşme korunur)
                if (tries++ % 3 == 2) relocate()
                connect()
                delay(4000)
                if (state.value == St.READY) return@launch
                wait = (wait * 2).coerceAtMost(10_000)
            }
        }
    }

    /** Televizyonun adresi değiştiyse ağda bulup yeni adresi kaydeder. Eşleşme anahtarı silinmez. */
    private suspend fun relocate() {
        val c = appCtx ?: return
        val found = runCatching { discover(c) }.getOrDefault(emptyList())
        if (found.isEmpty() || found.any { it.ip == ip && it.brand == brand }) return
        val name = p.getString("name", null)
        val sameBrand = found.filter { it.brand == brand }
        val tv = sameBrand.firstOrNull { it.name == name } ?: sameBrand.singleOrNull() ?: return
        p.edit().putString("ip", tv.ip).apply()
    }

    /** Ekran açılınca: bağlı görünüyorsa gerçekten bağlı mı diye bakar, değilse hemen yeniden bağlanır. */
    fun wakeCheck() {
        val host = ip ?: return
        when (state.value) {
            St.READY -> scope.launch {
                val ok = withTimeoutOrNull(2500) {
                    if (isBeko) Beko.probe(host, port) else ask("ssap://audio/getVolume") != null
                } == true
                if (!ok && state.value == St.READY) connect()
            }
            St.IDLE, St.FAIL -> connect()
            else -> {}
        }
    }

    fun close() {
        gen++
        retry?.cancel()
        pointer?.cancel(); pointer = null
        ws?.cancel(); ws = null
        pending.clear(); subs.clear()
        channel.value = null
    }

    private fun register(signed: Boolean) {
        val o = JSONObject(pairing)
        if (!signed) {
            val m = o.getJSONObject("manifest")
            m.remove("signed"); m.remove("signatures"); m.put("appVersion", "1.0")
            m.getJSONArray("permissions").put("CONTROL_INPUT_TEXT").put("CONTROL_MOUSE_AND_KEYBOARD")
        }
        p.getString("key", null)?.let { o.put("client-key", it) }
        regId = "reg" + ids.incrementAndGet()
        ws?.send(JSONObject().put("type", "register").put("id", regId).put("payload", o).toString())
        p.edit().putBoolean("signed", signed).apply()
    }

    private fun handle(m: JSONObject) {
        val id = m.optString("id")
        val type = m.optString("type")
        val pl = m.optJSONObject("payload") ?: JSONObject()
        if (id == regId) {
            when (type) {
                "registered" -> {
                    pl.optString("client-key").takeIf { it.isNotBlank() }?.let { p.edit().putString("key", it).apply() }
                    syncCurrentToSaved()
                    state.value = St.READY
                    error.value = null
                    scope.launch { afterReady() }
                }
                "response" -> if (pl.optString("pairingType") == "PROMPT") state.value = St.PROMPT
                "error" -> {
                    val e = m.optString("error")
                    if (e.contains("blacklisted", true) && p.getBoolean("signed", true)) { register(signed = false); return }
                    if (e.contains("cancel", true) || e.contains("reject", true) || e.contains("denied", true)) {
                        error.value = L("Televizyonda bağlantı reddedildi. Yeniden dene ve “Kabul et” de.", "The connection was rejected on the TV. Try again and choose “Accept”.", "Połączenie zostało odrzucone na telewizorze. Spróbuj ponownie i wybierz „Akceptuj”.")
                    } else error.value = L("Televizyon bağlantıyı kabul etmedi ($e)", "The TV didn't accept the connection ($e)", "Telewizor nie przyjął połączenia ($e)")
                    p.edit().remove("key").apply()
                    state.value = St.FAIL
                }
            }
            return
        }
        subs[id]?.let { it(pl); return }
        pending.remove(id)?.complete(if (type == "error") null else pl)
    }

    private fun send(type: String, uri: String, payload: JSONObject?, id: String = "c" + ids.incrementAndGet()): String {
        val o = JSONObject().put("type", type).put("id", id).put("uri", uri)
        if (payload != null) o.put("payload", payload)
        ws?.send(o.toString())
        return id
    }

    suspend fun ask(uri: String, payload: JSONObject? = null): JSONObject? {
        if (state.value != St.READY) return null
        val d = CompletableDeferred<JSONObject?>()
        val id = "q" + ids.incrementAndGet()
        pending[id] = d
        send("request", uri, payload, id)
        return withTimeoutOrNull(6000) { d.await() }.also { pending.remove(id) }
    }

    fun fire(uri: String, payload: JSONObject? = null) {
        if (state.value == St.READY) send("request", uri, payload)
    }

    private fun subscribe(uri: String, cb: (JSONObject) -> Unit) {
        val id = "s" + ids.incrementAndGet()
        subs[id] = cb
        send("subscribe", uri, null, id)
    }

    private suspend fun afterReady() {
        subscribe("ssap://audio/getVolume") { pl ->
            val v = pl.optJSONObject("volumeStatus")
            volume.value = v?.optInt("volume", volume.value) ?: pl.optInt("volume", volume.value)
            muted.value = v?.optBoolean("muteStatus", muted.value) ?: pl.optBoolean("muted", muted.value)
        }
        subscribe("ssap://com.webos.applicationManager/getForegroundAppInfo") { pl ->
            foreground.value = pl.optString("appId")
            track()
        }
        subscribe("ssap://tv/getCurrentChannel") { pl ->
            val id = pl.optString("channelId")
            channel.value = if (id.isBlank()) null else Channel(id, pl.optString("channelNumber"), pl.optString("channelName"))
            track()
        }
        openPointer()
        ask("ssap://com.webos.service.connectionmanager/getinfo")?.let { r ->
            val mac = r.optJSONObject("wifiInfo")?.optString("macAddress")?.takeIf { it.isNotBlank() }
            val wired = r.optJSONObject("wiredInfo")?.optString("macAddress")?.takeIf { it.isNotBlank() }
            val all = listOfNotNull(wired, mac).joinToString(",")
            if (all.isNotBlank()) {
                p.edit().putString("mac", all).apply()
                syncCurrentToSaved()
            }
        }
        loadApps()
        channels()
        refreshChannel()
        val my = gen
        scope.launch {
            while (my == gen && state.value == St.READY) {
                delay(15_000); refreshChannel()
                ask("ssap://com.webos.applicationManager/getForegroundAppInfo")?.optString("appId")?.let { if (it.isNotBlank() && it != foreground.value) { foreground.value = it; track() } }
            }
        }
    }

    suspend fun loadApps() {
        val r = ask("ssap://com.webos.applicationManager/listLaunchPoints") ?: return
        val a = r.optJSONArray("launchPoints") ?: JSONArray()
        val l = (0 until a.length()).map { a.getJSONObject(it) }
            .filter { !it.optBoolean("hidden") }
            .map { AppItem(it.optString("id"), it.optString("title"), it.optString("largeIcon").ifBlank { it.optString("icon") }.ifBlank { null }) }
        if (l.isEmpty()) return
        if (l != apps.value) {
            apps.value = l
            p.edit().putString("apps", JSONArray().apply { l.forEach { put(JSONObject().put("id", it.id).put("title", it.title).put("icon", it.icon ?: "")) } }.toString()).apply()
        }
        // simgeleri önceden indir; sekme açılınca hazır olsun
        l.forEach { a -> a.icon?.let { icon(it) } }
    }

    // ---------------- imleç ve tuşlar ----------------

    private suspend fun openPointer() {
        val r = ask("ssap://com.webos.service.networkinput/getPointerInputSocket") ?: return
        val path = r.optString("socketPath").ifBlank { return }
        val my = gen
        pointer = http.newWebSocket(Request.Builder().url(path).build(), object : WebSocketListener() {
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (my == gen && state.value == St.READY) scope.launch { delay(1500); if (my == gen) openPointer() }
            }
        })
    }

    private fun pt(type: String, vararg kv: Pair<String, Any>) {
        val sb = StringBuilder("type:").append(type).append('\n')
        kv.forEach { (k, v) -> sb.append(k).append(':').append(v).append('\n') }
        sb.append('\n')
        pointer?.send(sb.toString())
    }

    private fun bekoKey(name: String) {
        val host = ip ?: return
        if (state.value != St.READY) return
        scope.launch { Beko.sendKey(host, port, name) }
    }

    fun move(dx: Int, dy: Int) { if (!isBeko) pt("move", "dx" to dx, "dy" to dy, "down" to 0) }
    fun click() { if (!isBeko) pt("click") }
    fun scroll(dy: Int) { if (!isBeko) pt("scroll", "dx" to 0, "dy" to dy) }
    fun button(name: String) {
        if (isBeko) bekoKey(name)
        else if (pointer != null) pt("button", "name" to name)
    }

    fun volUp() = if (isBeko) bekoKey("VOL_UP") else fire("ssap://audio/volumeUp")
    fun volDown() = if (isBeko) bekoKey("VOL_DOWN") else fire("ssap://audio/volumeDown")
    fun mute() {
        if (isBeko) { muted.value = !muted.value; bekoKey("MUTE") }
        else fire("ssap://audio/setMute", JSONObject().put("mute", !muted.value))
    }
    fun powerOff() = if (isBeko) bekoKey("POWER") else fire("ssap://system/turnOff")
    fun play() = if (isBeko) bekoKey("PLAY") else fire("ssap://media.controls/play")
    fun pause() = if (isBeko) bekoKey("PAUSE") else fire("ssap://media.controls/pause")
    fun rewind() = if (isBeko) bekoKey("REWIND") else fire("ssap://media.controls/rewind")
    fun forward() = if (isBeko) bekoKey("FORWARD") else fire("ssap://media.controls/fastForward")
    fun chUp() { if (isBeko) bekoKey("CH_UP") else fire("ssap://tv/channelUp"); recheck() }
    fun chDown() { if (isBeko) bekoKey("CH_DOWN") else fire("ssap://tv/channelDown"); recheck() }
    fun launch(id: String) = fire("ssap://system.launcher/launch", JSONObject().put("id", id))
    fun type(text: String) = fire("ssap://com.webos.service.ime/insertText", JSONObject().put("text", text).put("replace", 0))
    fun erase(n: Int) = fire("ssap://com.webos.service.ime/deleteCharacters", JSONObject().put("count", n))
    fun enter() = fire("ssap://com.webos.service.ime/sendEnterKey")
    fun toast(msg: String) = fire("ssap://system.notifications/createToast", JSONObject().put("message", msg))

    private val ytRe = Regex("(?:youtube\\.com/(?:watch\\?(?:.*&)?v=|shorts/|live/|embed/)|youtu\\.be/)([A-Za-z0-9_-]{11})")
    private val hostRe = Regex("^(?:[a-z0-9-]+\\.)+[a-z]{2,}(?::\\d+)?(?:[/?#].*)?$", RegexOption.IGNORE_CASE)
    private val ipRe = Regex("^\\d{1,3}(?:\\.\\d{1,3}){3}(?::\\d+)?(?:[/?#].*)?$")

    /** Yazılanı her zaman aynı kurala göre yorumlar. */
    fun target(raw: String): Target? {
        val t = raw.trim()
        if (t.isEmpty()) return null
        val linkInText = Regex("https?://\\S+").find(t)?.value
        val cand = linkInText ?: t
        val withScheme = when {
            cand.startsWith("http://", true) || cand.startsWith("https://", true) -> cand
            !cand.contains(' ') && (hostRe.matches(cand) || ipRe.matches(cand)) -> "https://$cand"
            else -> null
        }
        if (withScheme != null) {
            ytRe.find(withScheme)?.groupValues?.get(1)?.let { return Target.Video(withScheme, it) }
            Regex("netflix\\.com/(?:[a-z]{2}(?:-[a-z]{2})?/)?((?:title|watch)/\\d+)", RegexOption.IGNORE_CASE).find(withScheme)?.groupValues?.get(1)
                ?.let { return Target.Netflix(withScheme, it) }
            val host = runCatching { java.net.URI(withScheme.replace(" ", "%20")).host }.getOrNull()?.removePrefix("www.") ?: cand
            return Target.Site(withScheme.replace(" ", "%20"), host)
        }
        return Target.Search("https://www.google.com/search?q=" + java.net.URLEncoder.encode(t, "UTF-8"), t)
    }

    /** Televizyonda açar; tarayıcı isteği reddederse tarayıcı uygulamasını doğrudan dener. */
    suspend fun open(raw: String, quiet: Boolean = false): Boolean {
        val tg = target(raw) ?: return false
        if (state.value != St.READY) { say(L("Televizyon bağlı değil", "TV not connected", "Telewizor nie jest połączony")); return false }
        fun good(r: JSONObject?) = r != null && r.optBoolean("returnValue", true)
        val ok = when (tg) {
            is Target.Video -> good(ask("ssap://system.launcher/launch", JSONObject().put("id", "youtube.leanback.v4").put("contentId", tg.id)))
            is Target.Netflix -> good(ask("ssap://system.launcher/launch", JSONObject().put("id", "netflix").put("contentId", "m=https://www.netflix.com/${tg.path}&source_type=4")))
            else -> good(ask("ssap://system.launcher/open", JSONObject().put("target", tg.url))) ||
                good(ask("ssap://system.launcher/launch", JSONObject().put("id", "com.webos.app.browser").put("target", tg.url)))
        }
        if (ok) remember(raw.trim())
        if (!quiet) {
            if (ok) say(when (tg) { is Target.Video -> L("YouTube'da açıldı", "Opened in YouTube", "Otwarto w YouTube"); is Target.Netflix -> L("Netflix'te açıldı", "Opened in Netflix", "Otwarto w Netflix"); is Target.Search -> L("Arama açıldı", "Search opened", "Otwarto wyszukiwanie"); is Target.Site -> L("${tg.host} açıldı", "${tg.host} opened", "Otwarto ${tg.host}") })
            else say(L("Televizyon açamadı", "The TV couldn't open it", "Telewizor nie mógł tego otworzyć"))
        }
        return ok
    }

    private fun remember(s: String) {
        val l = (listOf(s) + recent.value.filter { it != s }).take(8)
        recent.value = l
        p.edit().putString("recent", l.joinToString("\n")).apply()
    }

    /** Netflix kendi ekran klavyesini kullanır; aramayı doğrudan Netflix'e iletiriz. */
    suspend fun netflixSearch(q: String): Boolean {
        val t = q.trim()
        if (t.isEmpty() || state.value != St.READY) return false
        val enc = java.net.URLEncoder.encode(t, "UTF-8").replace("+", "%20")
        val r = ask("ssap://system.launcher/launch", JSONObject().put("id", "netflix").put("contentId", "m=https://www.netflix.com/search?q=$enc&source_type=4"))
        return r != null && r.optBoolean("returnValue", true)
    }

    val inNetflix: Boolean get() = foreground.value.contains("netflix", true)

    fun forgetRecent(s: String) {
        val l = recent.value.filter { it != s }
        recent.value = l
        p.edit().putString("recent", l.joinToString("\n")).apply()
    }

    fun openLink(raw: String) = scope.launch { open(raw) }

    // ---------------- kanallar ve girişler ----------------

    /** Kanal listesi önceden alınıp saklanır; sayfa açılınca beklemeden görünür. */
    val channelList = MutableStateFlow<List<Channel>>(emptyList())
    private var channelsAt = 0L

    suspend fun channels(force: Boolean = false): List<Channel> {
        if (!force && channelList.value.isNotEmpty() && System.currentTimeMillis() - channelsAt < 30 * 60_000L) return channelList.value
        if (isBeko) {
            val host = ip ?: return channelList.value
            val l = Beko.getChannelList(host, port)
            if (l.isNotEmpty()) { channelList.value = l; channelsAt = System.currentTimeMillis() }
            return channelList.value
        }
        val r = ask("ssap://tv/getChannelList") ?: return channelList.value
        val a = r.optJSONArray("channelList") ?: return channelList.value
        val l = (0 until a.length()).map { a.getJSONObject(it) }
            .filter { !it.optBoolean("skipped") && !it.optBoolean("Invisible") }
            .map { Channel(it.optString("channelId"), it.optString("channelNumber"), it.optString("channelName")) }
        if (l.isNotEmpty()) { channelList.value = l; channelsAt = System.currentTimeMillis() }
        return channelList.value
    }

    /** Şu anki kanalı televizyondan sorar (bazı modeller değişince haber vermiyor). */
    suspend fun refreshChannel() {
        if (isBeko) {
            val host = ip ?: return
            Beko.getCurrentChannel(host, port)?.let { channel.value = it; track() }
            return
        }
        val r = ask("ssap://tv/getCurrentChannel") ?: return
        val id = r.optString("channelId")
        if (id.isNotBlank()) { channel.value = Channel(id, r.optString("channelNumber"), r.optString("channelName")); track() }
    }

    private fun recheck() = scope.launch { delay(1200); refreshChannel(); delay(2500); refreshChannel() }

    fun openChannel(c: Channel) {
        if (isBeko) {
            val host = ip ?: return
            val svc = c.id.substringBefore(':', "DTV").ifBlank { "DTV" }
            val num = c.number.ifBlank { c.id.substringAfter(':', "") }
            if (num.isNotBlank()) scope.launch { Beko.setChannel(host, port, num, svc) }
        } else {
            fire("ssap://tv/openChannel", JSONObject().put("channelId", c.id))
        }
        channel.value = c // hemen göster, sonra televizyondan doğrula
        track()
        recheck()
    }

    fun openChannelNumber(n: String) {
        // önce listeden id bul (tam eşleşme öncelikli), bulamazsan rakamları tuş olarak gönder
        scope.launch {
            val l = channels()
            val c = l.firstOrNull { it.number == n } ?: l.firstOrNull { it.number.trimStart('0') == n.trimStart('0') }
            if (c != null) openChannel(c)
            else { n.forEach { button(it.toString()); delay(120) }; delay(1500); refreshChannel(); delay(2000); refreshChannel() }
        }
    }

    suspend fun inputs(): List<Input> {
        val r = ask("ssap://tv/getExternalInputList") ?: return emptyList()
        val a = r.optJSONArray("devices") ?: return emptyList()
        return (0 until a.length()).map { a.getJSONObject(it) }
            .map { Input(it.optString("id"), it.optString("label").ifBlank { it.optString("id") }, it.optBoolean("connected")) }
    }

    fun switchInput(i: Input) = fire("ssap://tv/switchInput", JSONObject().put("inputId", i.id))
    fun setVolume(v: Int) = fire("ssap://audio/setVolume", JSONObject().put("volume", v.coerceIn(0, 100)))

    // ---------------- açma (Wake-on-LAN) ----------------

    val canWake: Boolean get() = !p.getString("mac", null).isNullOrBlank()

    suspend fun wake(c: Context) = withContext(Dispatchers.IO) {
        val macs = p.getString("mac", null)?.split(',')?.filter { it.isNotBlank() } ?: return@withContext false
        val targets = mutableListOf("255.255.255.255")
        ip?.substringBeforeLast('.')?.let { targets += "$it.255" }
        runCatching {
            DatagramSocket().use { s ->
                s.broadcast = true
                repeat(4) {
                    macs.forEach { mac ->
                        val hex = mac.filter { it.isLetterOrDigit() }
                        if (hex.length != 12) return@forEach
                        val mb = ByteArray(6) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
                        val pkt = ByteArray(102) { 0xFF.toByte() }
                        for (i in 0 until 16) System.arraycopy(mb, 0, pkt, 6 + i * 6, 6)
                        targets.forEach { t -> s.send(DatagramPacket(pkt, pkt.size, InetAddress.getByName(t), 9)) }
                    }
                    Thread.sleep(150)
                }
            }
        }
        launchReconnect()
        true
    }

    private fun launchReconnect() = scope.launch {
        repeat(8) {
            delay(2500)
            if (state.value == St.READY) return@launch
            connect()
        }
    }

    // ---------------- arama (SSDP + Beko ağ taraması) ----------------

    suspend fun discover(c: Context): List<Found> = coroutineScope {
        val lgDeferred = async(Dispatchers.IO) { discoverLg(c) }
        val bekoDeferred = async(Dispatchers.IO) { Beko.scanSubnet() }
        val out = LinkedHashMap<String, Found>()
        lgDeferred.await().forEach { out[it.ip] = it }
        bekoDeferred.await().forEach { out.putIfAbsent(it.ip, it) }
        out.values.toList()
    }

    private suspend fun discoverLg(c: Context): List<Found> = withContext(Dispatchers.IO) {
        val wm = c.applicationContext.getSystemService(WifiManager::class.java)
        val lock = wm.createMulticastLock("kumanda").apply { setReferenceCounted(false); acquire() }
        val out = LinkedHashMap<String, Found>()
        try {
            DatagramSocket().use { s ->
                s.soTimeout = 600
                val msg = ("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\n" +
                    "ST: urn:lge-com:service:webos-second-screen:1\r\n\r\n").toByteArray()
                val group = InetAddress.getByName("239.255.255.250")
                val end = System.currentTimeMillis() + 3500
                var sent = 0
                val buf = ByteArray(2048)
                while (System.currentTimeMillis() < end) {
                    if (sent < 3) { s.send(DatagramPacket(msg, msg.size, group, 1900)); sent++ }
                    try {
                        val pk = DatagramPacket(buf, buf.size)
                        s.receive(pk)
                        val txt = String(pk.data, 0, pk.length)
                        val ipAddr = pk.address.hostAddress ?: continue
                        val hdr = txt.lines().associate { l ->
                            val k = l.substringBefore(':', "").trim().lowercase()
                            k to l.substringAfter(':', "").trim()
                        }
                        val nm = hdr["dlnadevicename.lge.com"]?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrNull() }
                            ?: "LG televizyon"
                        out[ipAddr] = Found(ipAddr, nm, TvBrand.LG)
                    } catch (_: java.net.SocketTimeoutException) {
                    }
                }
            }
        } catch (_: Exception) {
        } finally {
            runCatching { lock.release() }
        }
        out.values.toList()
    }

    // ---------------- uygulama simgeleri ----------------

    private val icons = ConcurrentHashMap<String, Bitmap>()
    private var iconDir: java.io.File? = null

    /** Bellekte varsa hemen verir (ekranda gecikme olmasın diye). */
    fun iconNow(url: String): Bitmap? = icons[url]

    /** Önce bellek, sonra telefondaki kopya, en son televizyondan indirir ve saklar. */
    suspend fun icon(url: String): Bitmap? = icons[url] ?: withContext(Dispatchers.IO) {
        val name = MessageDigest.getInstance("SHA-1").digest(url.substringAfter("/resources/", url).toByteArray()).joinToString("") { "%02x".format(it) }
        val f = iconDir?.let { java.io.File(it, "$name.png") }
        val disk = f?.takeIf { it.exists() }?.let { runCatching { BitmapFactory.decodeFile(it.path) }.getOrNull() }
        if (disk != null) { icons[url] = disk; return@withContext disk }
        runCatching {
            http.newCall(Request.Builder().url(url).build()).execute().use { r ->
                r.body?.bytes()?.let { b ->
                    runCatching { f?.writeBytes(b) }
                    BitmapFactory.decodeByteArray(b, 0, b.size)
                }
            }
        }.getOrNull()?.also { icons[url] = it }
    }
}
