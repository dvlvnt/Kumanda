package com.dvlvnt.kumanda.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.concurrent.TimeUnit

/**
 * Beko / Arçelik / Grundig Smart Inter@ctive TV yerel ağ protokolü (HTTP :8085).
 * Bağlantı yalnızca evdeki Wi-Fi içinde kalır.
 */
object Beko {
    const val DEFAULT_PORT = 8085

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .build()
    }

    private val probeClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(1200, TimeUnit.MILLISECONDS)
            .readTimeout(1500, TimeUnit.MILLISECONDS)
            .build()
    }

    /** Mantıksal tuş adı -> (keyid, keysymbol). */
    private val keys: Map<String, Pair<Int, Int>> = mapOf(
        "POWER" to (-2544 to -4081),
        "MUTE" to (-2539 to -4018),
        "VOL_UP" to (-2475 to -4020),
        "VOL_DOWN" to (-2476 to -4019),
        "CH_UP" to (-2464 to -4026),
        "CH_DOWN" to (-2465 to -4025),
        "MENU" to (-2547 to -4078),
        "HOME" to (-2547 to -4078),
        "EXIT" to (-2534 to -3998),
        "BACK" to (-2542 to -3979),
        "LEFT" to (-2495 to -4096),
        "RIGHT" to (-2494 to -4095),
        "UP" to (-2493 to -4094),
        "DOWN" to (-2492 to -4093),
        "ENTER" to (-2490 to 13),
        "TOOLS" to (-2506 to -4079),
        "SOURCE" to (-2541 to -3992),
        "INFO" to (-2536 to -4069),
        "GUIDE" to (-2536 to -4069),
        "FAV" to (-2557 to -4071),
        "TXT" to (-2543 to -3990),
        "0" to (-2533 to 48),
        "1" to (-2532 to 49),
        "2" to (-2531 to 50),
        "3" to (-2530 to 51),
        "4" to (-2529 to 52),
        "5" to (-2528 to 53),
        "6" to (-2527 to 54),
        "7" to (-2526 to 55),
        "8" to (-2525 to 56),
        "9" to (-2524 to 57),
        "REC" to (-2535 to -4010),
        "PLAY" to (-2548 to -4015),
        "PAUSE" to (-2480 to -4086),
        "STOP" to (-2545 to -4014),
        "REWIND" to (-2538 to -4005),
        "FORWARD" to (-2555 to -4023),
        "NEXT" to (-2546 to -4004),
        "LANGUAGE" to (-2549 to -3984),
        "SUBTITLE" to (-2507 to -4064),
        "RED" to (-2523 to -4030),
        "GREEN" to (-2522 to -4029),
        "YELLOW" to (-2521 to -4028),
        "BLUE" to (-2520 to -4027),
    )

    private fun get(host: String, port: Int, path: String, fast: Boolean = false): String? = runCatching {
        val c = if (fast) probeClient else client
        c.newCall(Request.Builder().url("http://$host:$port$path").build()).execute().use { r ->
            if (!r.isSuccessful) return null
            r.body?.string()
        }
    }.getOrNull()

    /** Verilen IP:port üzerinde Beko/Arçelik/Grundig Smart TV servisi çalışıyor mu? */
    suspend fun probe(host: String, port: Int = DEFAULT_PORT): Boolean = withContext(Dispatchers.IO) {
        get(host, port, "/getchannel", fast = true) != null || get(host, port, "/nowlist", fast = true) != null
    }

    suspend fun sendKey(host: String, port: Int, name: String): Boolean = withContext(Dispatchers.IO) {
        val (id, sym) = keys[name.uppercase()] ?: return@withContext false
        val body = get(host, port, "/sendrcpackage?keyid=$id&keysymbol=$sym")
        body != null
    }

    suspend fun getCurrentChannel(host: String, port: Int): Channel? = withContext(Dispatchers.IO) {
        val txt = get(host, port, "/getchannel") ?: return@withContext null
        runCatching {
            val ch = JSONObject(txt).optJSONObject("channel") ?: return@withContext null
            val num = ch.optString("channelNumber").ifBlank { ch.optInt("channelNumber", -1).takeIf { it >= 0 }?.toString() ?: "" }
            val name = ch.optString("channelName")
            val svc = ch.optString("serviceType").ifBlank { "DTV" }
            if (num.isBlank() && name.isBlank()) null else Channel("$svc:$num", num, name)
        }.getOrNull()
    }

    suspend fun getChannelList(host: String, port: Int): List<Channel> = withContext(Dispatchers.IO) {
        val txt = get(host, port, "/nowlist") ?: return@withContext emptyList()
        runCatching {
            val arr = JSONObject(txt).optJSONArray("eventList") ?: return@withContext emptyList()
            val out = LinkedHashMap<String, Channel>()
            for (i in 0 until arr.length()) {
                val ch = arr.optJSONObject(i)?.optJSONObject("channel") ?: continue
                val num = ch.optString("channelNumber").ifBlank { ch.optInt("channelNumber", -1).takeIf { it >= 0 }?.toString() ?: "" }
                val name = ch.optString("channelName")
                val svc = ch.optString("serviceType").ifBlank { "DTV" }
                if (num.isNotBlank()) {
                    val id = "$svc:$num"
                    out.putIfAbsent(id, Channel(id, num, name))
                }
            }
            out.values.toList()
        }.getOrDefault(emptyList())
    }

    suspend fun setChannel(host: String, port: Int, number: String, serviceType: String = "DTV"): Boolean = withContext(Dispatchers.IO) {
        val svc = serviceType.ifBlank { "DTV" }
        get(host, port, "/setchannel?no=$number&service=$svc") != null
    }

    /** Yerel Wi-Fi alt ağındaki 8085 portunu hızlıca tarayıp Beko/Arçelik/Grundig TV'leri bulur. */
    suspend fun scanSubnet(exclude: Set<String> = emptySet(), port: Int = DEFAULT_PORT): List<Found> = withContext(Dispatchers.IO) {
        val myIp = localIpv4() ?: return@withContext emptyList()
        val prefix = myIp.substringBeforeLast('.', "")
        if (prefix.isBlank()) return@withContext emptyList()
        val sem = Semaphore(64)
        coroutineScope {
            (1..254).map { hostByte ->
                async(Dispatchers.IO) {
                    val candidate = "$prefix.$hostByte"
                    if (candidate == myIp || candidate in exclude) return@async null
                    sem.withPermit {
                        if (!tcpOpen(candidate, port, 300)) return@withPermit null
                        if (probe(candidate, port)) Found(candidate, "Beko / Arçelik TV", TvBrand.BEKO, port) else null
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    private fun tcpOpen(host: String, port: Int, timeoutMs: Int): Boolean = runCatching {
        Socket().use { s ->
            s.connect(InetSocketAddress(host, port), timeoutMs)
            true
        }
    }.getOrDefault(false)

    private fun localIpv4(): String? = runCatching {
        val ifaces = NetworkInterface.getNetworkInterfaces() ?: return null
        while (ifaces.hasMoreElements()) {
            val iface = ifaces.nextElement()
            if (!iface.isUp || iface.isLoopback) continue
            val addrs = iface.inetAddresses
            while (addrs.hasMoreElements()) {
                val a = addrs.nextElement()
                if (a is Inet4Address && a.isSiteLocalAddress) return a.hostAddress
            }
        }
        null
    }.getOrNull()
}
