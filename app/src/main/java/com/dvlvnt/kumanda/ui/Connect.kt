package com.dvlvnt.kumanda.ui

import com.dvlvnt.kumanda.L
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dvlvnt.kumanda.net.Beko
import com.dvlvnt.kumanda.net.Found
import com.dvlvnt.kumanda.net.St
import com.dvlvnt.kumanda.net.Tv
import com.dvlvnt.kumanda.net.TvBrand

/** Televizyonu bul, eşleş. */
@Composable
fun Connect() {
    val ctx = LocalContext.current
    val state by Tv.state.collectAsState()
    val adding by Tv.addingNew.collectAsState()
    val err by Tv.error.collectAsState()
    if (adding) BackHandler { Tv.cancelAddTv() }
    var found by remember { mutableStateOf<List<Found>>(emptyList()) }
    var scanning by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    var manual by remember { mutableStateOf("") }
    var manualBrand by remember { mutableStateOf(TvBrand.LG) }
    var showManual by remember { mutableStateOf(false) }

    LaunchedEffect(round) {
        scanning = true
        found = Tv.discover(ctx)
        scanning = false
        if (found.isEmpty()) showManual = true
    }

    Column(
        Modifier.fillMaxSize().background(K.Body).safeDrawingPadding().imePadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
    ) {
        UpdateBanner()
        if (adding) {
            Row(
                Modifier.clip(RoundedCornerShape(12.dp)).clickable { Tv.cancelAddTv() }.padding(vertical = 6.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = K.Ink, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(L("Kumandaya dön", "Back to remote", "Wróć do pilota"), style = T.bodyB)
            }
            Spacer(Modifier.height(6.dp))
        } else {
            Spacer(Modifier.height(12.dp))
        }
        TvArt(state)
        Spacer(Modifier.height(24.dp))

        when (state) {
            St.PROMPT -> {
                Text(L("Televizyona bak", "Look at the TV", "Spójrz na telewizor"), style = T.title)
                Spacer(Modifier.height(8.dp))
                Text(
                    L("Normal kumandanla “Kabul et”i seç. Bu bir kereye mahsus, sonra hep hatırlar.", "Choose “Accept” with your normal remote. This is only needed once.", "Wybierz „Akceptuj” zwykłym pilotem. Trzeba to zrobić tylko raz."),
                    style = T.body.copy(color = K.Soft),
                )
                return@Column
            }
            St.CONNECTING -> {
                Text(L("Bağlanıyor", "Connecting", "Łączenie"), style = T.title)
                Spacer(Modifier.height(8.dp))
                Text(L("${Tv.name} ile konuşuyorum…", "Talking to ${Tv.name}…", "Łączę się z ${Tv.name}…"), style = T.body.copy(color = K.Soft))
                return@Column
            }
            else -> {}
        }

        Text(L("Televizyonunu bul", "Find your TV", "Znajdź telewizor"), style = T.title)
        Spacer(Modifier.height(8.dp))
        Text(L("Telefon ve televizyon aynı Wi-Fi'de olmalı, televizyon açık olmalı.", "The phone and TV must be on the same Wi-Fi, and the TV must be on.", "Telefon i telewizor muszą być w tej samej sieci Wi-Fi, a telewizor musi być włączony."), style = T.body.copy(color = K.Soft))
        if (err != null && state == St.FAIL) {
            Spacer(Modifier.height(14.dp))
            Text(err!!, style = T.bodyB.copy(color = K.Red))
        }
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (scanning) L("Aranıyor…", "Searching…", "Wyszukiwanie…") else if (found.isEmpty()) L("Bulunamadı", "Not found", "Nie znaleziono") else L("Bulunanlar", "Found", "Znalezione"), style = T.h)
            Spacer(Modifier.weight(1f))
            if (!scanning) TextButton(onClick = { round++ }) {
                Icon(Icons.Rounded.Refresh, null, tint = K.Ink)
                Spacer(Modifier.width(6.dp))
                Text(L("Yeniden ara", "Search again", "Szukaj ponownie"), style = T.bodyB)
            }
        }
        Spacer(Modifier.height(8.dp))
        found.forEach { f ->
            KeyCap(Modifier.fillMaxWidth().padding(vertical = 6.dp), onClick = { Tv.connect(f) }) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(K.Dark), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Tv, null, tint = Color.White)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(f.name, style = T.bodyB)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (f.brand == TvBrand.BEKO) "Beko" else "LG",
                                style = T.key.copy(color = Color.White, fontSize = 11.sp),
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .background(if (f.brand == TvBrand.BEKO) K.Orange else K.Dark)
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                        Text(f.ip, style = T.small)
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = K.Orange)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        if (!showManual) {
            Text(
                L("Listede yok mu? Adresi elle yaz", "Not in the list? Enter the address", "Nie ma na liście? Wpisz adres"),
                style = T.bodyB.copy(color = K.Soft),
                modifier = Modifier.clickable { showManual = true }.padding(vertical = 8.dp),
            )
        } else {
            Text(L("Elle bağlan", "Connect manually", "Połącz ręcznie"), style = T.h)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(12.dp)).background(K.KeyEdge.copy(alpha = 0.35f)).padding(3.dp)) {
                listOf(TvBrand.LG to "LG (webOS)", TvBrand.BEKO to "Beko / Arçelik / Grundig").forEach { (b, label) ->
                    val on = manualBrand == b
                    Box(
                        Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (on) K.Key else Color.Transparent)
                            .clickable { manualBrand = b },
                        contentAlignment = Alignment.Center,
                    ) { Text(label, style = T.key.copy(color = if (on) K.Ink else K.Soft, fontSize = 12.sp), maxLines = 1) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (manualBrand == TvBrand.BEKO) L(
                    "Televizyonda: Menü → Ayarlar → Ağ ayarları. Orada IP adresi yazar (örneğin 192.168.1.34).",
                    "On the TV: Menu → Settings → Network settings. The IP address is shown there (e.g. 192.168.1.34).",
                    "Na telewizorze: Menu → Ustawienia → Ustawienia sieci. Tam jest adres IP (np. 192.168.1.34).",
                ) else L(
                    "Televizyonda: Ayarlar → Ağ → Wi-Fi bağlantısı → Gelişmiş ayarlar. Orada IP adresi yazar (örneğin 192.168.1.34).",
                    "On the TV: Settings → Network → Wi-Fi connection → Advanced settings. The IP address is shown there (e.g. 192.168.1.34).",
                    "Na telewizorze: Ustawienia → Sieć → Połączenie Wi-Fi → Ustawienia zaawansowane. Tam jest adres IP (np. 192.168.1.34).",
                ),
                style = T.small,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    manual, { manual = it.filter { c -> c.isDigit() || c == '.' }.take(15) },
                    singleLine = true, placeholder = { Text("192.168.1.34", style = T.body.copy(color = K.KeyEdge)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = T.bodyB, shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = K.Orange, unfocusedBorderColor = K.KeyEdge, focusedContainerColor = K.Key, unfocusedContainerColor = K.Key),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(10.dp))
                val ok = Regex("""\d{1,3}(\.\d{1,3}){3}""").matches(manual)
                KeyCap(
                    Modifier.size(56.dp),
                    tone = if (ok) Tone.ORANGE else Tone.LIGHT,
                    onClick = {
                        if (ok) {
                            val nm = if (manualBrand == TvBrand.BEKO) "Beko TV" else "LG televizyon"
                            val pt = if (manualBrand == TvBrand.BEKO) Beko.DEFAULT_PORT else 0
                            Tv.connect(Found(manual, nm, manualBrand, pt))
                        }
                    },
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, L("Bağlan", "Connect", "Połącz"), tint = if (ok) Color.White else K.KeyEdge)
                }
            }
        }
        Spacer(Modifier.height(36.dp))
        About(Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
    }
}

/** Çizgi bir televizyon; arama sırasında ekranında dalgalar, onay beklerken yanıp sönen bir kutu. */
@Composable
private fun TvArt(state: St) {
    if (state == St.PROMPT) { PromptArt(); return }
    val t by rememberInfiniteTransition(label = "tv").animateFloat(0f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Restart), label = "w")
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val w = size.width * 0.62f
        val h = w * 0.58f
        val left = (size.width - w) / 2
        val top = 6.dp.toPx()
        drawRoundRect(K.Dark, Offset(left, top), Size(w, h), CornerRadius(14.dp.toPx()))
        drawRoundRect(K.Pad, Offset(left + 8.dp.toPx(), top + 8.dp.toPx()), Size(w - 16.dp.toPx(), h - 16.dp.toPx()), CornerRadius(8.dp.toPx()))
        drawRoundRect(K.Dark, Offset(size.width / 2 - 40.dp.toPx(), top + h + 6.dp.toPx()), Size(80.dp.toPx(), 6.dp.toPx()), CornerRadius(3.dp.toPx()))
        val cx = size.width / 2
        val cy = top + h / 2
        for (i in 0..2) {
            val ph = (t + i / 3f) % 1f
            drawCircle(K.Orange.copy(alpha = (1f - ph) * 0.8f), radius = 8.dp.toPx() + ph * 40.dp.toPx(), center = Offset(cx, cy), style = Stroke(2.dp.toPx()))
        }
    }
}

/**
 * Onay ekranı canlandırması: televizyonda onay penceresi, yanında normal kumanda.
 * Sağ ok → seçim "Kabul et"e kayar → OK basılır → yeşil tik. Döngü halinde tekrarlar.
 */
@Composable
private fun PromptArt() {
    val ms by rememberInfiniteTransition(label = "p").animateFloat(0f, 4800f, infiniteRepeatable(tween(4800, easing = LinearEasing), RepeatMode.Restart), label = "t")
    val tm = rememberTextMeasurer()
    val q = L("Bağlanmaya izin verilsin mi?", "Allow this connection?", "Zezwolić na połączenie?")
    val no = L("Reddet", "Decline", "Odrzuć")
    val yes = L("Kabul et", "Accept", "Akceptuj")
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val d = density
        // zaman çizelgesi
        val rightPress = ms in 900f..1150f
        val focusYes = ms > 1050f
        val okPress = ms in 2000f..2250f
        val accepted = ms > 2200f
        val fade = if (ms > 4300f) 1f - (ms - 4300f) / 500f else 1f

        // televizyon
        val w = size.width * 0.70f
        val h = w * 0.56f
        val left = size.width * 0.06f
        val top = 6 * d
        drawRoundRect(K.Dark, Offset(left, top), Size(w, h), CornerRadius(14 * d))
        drawRoundRect(K.Pad, Offset(left + 8 * d, top + 8 * d), Size(w - 16 * d, h - 16 * d), CornerRadius(8 * d))
        drawRoundRect(K.Dark, Offset(left + w / 2 - 36 * d, top + h + 6 * d), Size(72 * d, 6 * d), CornerRadius(3 * d))

        // onay penceresi
        val dw = w * 0.78f; val dh = h * 0.56f
        val dx = left + (w - dw) / 2; val dy = top + (h - dh) / 2
        drawRoundRect(K.Panel.copy(alpha = fade), Offset(dx, dy), Size(dw, dh), CornerRadius(8 * d))
        val qt = tm.measure(q, T.key.copy(color = K.Ink.copy(alpha = fade), fontSize = 10.sp))
        drawText(qt, topLeft = Offset(dx + (dw - qt.size.width) / 2, dy + 8 * d))
        val bw = dw * 0.40f; val bh = dh * 0.30f
        val by = dy + dh - bh - 8 * d
        val noX = dx + dw * 0.07f
        val yesX = dx + dw - bw - dw * 0.07f
        fun button(x: Float, label: String, focused: Boolean, flash: Boolean) {
            val bg = when { flash -> K.Orange; focused -> K.Dark; else -> K.KeyEdge.copy(alpha = 0.6f) }
            drawRoundRect(bg.copy(alpha = bg.alpha * fade), Offset(x, by), Size(bw, bh), CornerRadius(6 * d))
            val lt = tm.measure(label, T.key.copy(color = (if (focused || flash) Color.White else K.Ink).copy(alpha = fade), fontSize = 10.sp))
            drawText(lt, topLeft = Offset(x + (bw - lt.size.width) / 2, by + (bh - lt.size.height) / 2))
        }
        button(noX, no, focused = !focusYes, flash = false)
        button(yesX, yes, focused = focusYes, flash = okPress || (accepted && ms < 2600f))
        if (accepted) {
            val k = ((ms - 2200f) / 300f).coerceIn(0f, 1f) * fade
            val c = Offset(dx + dw - 2 * d, dy + 2 * d)
            drawCircle(K.Green.copy(alpha = k), 11 * d, c)
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(c.x - 5 * d, c.y); lineTo(c.x - 1.5f * d, c.y + 3.5f * d); lineTo(c.x + 5 * d, c.y - 4 * d)
            }
            drawPath(path, Color.White.copy(alpha = k), style = Stroke(2.4f * d, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        }

        // normal kumanda
        val rw = 52 * d; val rh = 150 * d
        val rx = size.width * 0.80f; val ry = 34 * d
        drawRoundRect(K.Dark, Offset(rx, ry), Size(rw, rh), CornerRadius(24 * d))
        val ccx = rx + rw / 2; val ccy = ry + 52 * d
        drawCircle(Color(0xFF3A3C42), 20 * d, Offset(ccx, ccy))
        // sağ ok
        val arrow = androidx.compose.ui.graphics.Path().apply {
            moveTo(ccx + 12 * d, ccy - 5 * d); lineTo(ccx + 18 * d, ccy); lineTo(ccx + 12 * d, ccy + 5 * d)
        }
        drawPath(arrow, if (rightPress) K.Orange else Color.White.copy(alpha = 0.6f), style = Stroke(2.4f * d, cap = androidx.compose.ui.graphics.StrokeCap.Round))
        // OK tuşu
        drawCircle(if (okPress) K.OrangeEdge else K.Orange, (if (okPress) 8.5f else 10f) * d, Offset(ccx, ccy))
        // diğer tuşlar
        for (i in 0..2) drawRoundRect(Color(0xFF3A3C42), Offset(rx + 12 * d, ry + 88 * d + i * 16 * d), Size(rw - 24 * d, 8 * d), CornerRadius(4 * d))
        // basma halkası
        if (rightPress) drawCircle(K.Orange.copy(alpha = 0.35f), 26 * d, Offset(ccx + 15 * d, ccy))
        if (okPress) drawCircle(K.Orange.copy(alpha = 0.35f), 22 * d, Offset(ccx, ccy))
    }
}

