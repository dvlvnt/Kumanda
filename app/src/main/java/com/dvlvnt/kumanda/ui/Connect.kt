package com.dvlvnt.kumanda.ui

import com.dvlvnt.kumanda.L
import androidx.compose.animation.core.RepeatMode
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
import com.dvlvnt.kumanda.net.Found
import com.dvlvnt.kumanda.net.St
import com.dvlvnt.kumanda.net.Tv

/** Televizyonu bul, eşleş. */
@Composable
fun Connect() {
    val ctx = LocalContext.current
    val state by Tv.state.collectAsState()
    val err by Tv.error.collectAsState()
    var found by remember { mutableStateOf<List<Found>>(emptyList()) }
    var scanning by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    var manual by remember { mutableStateOf("") }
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
        Spacer(Modifier.height(12.dp))
        TvArt(state)
        Spacer(Modifier.height(24.dp))

        when (state) {
            St.PROMPT -> {
                Text(L("Televizyona bak", "Look at the TV", "Spójrz na telewizor"), style = T.title)
                Spacer(Modifier.height(8.dp))
                Text(
                    L("Ekranda bir bağlantı isteği çıktı. Normal kumandanla “Kabul et”i seç. Bu bir kereye mahsus, sonra hep hatırlar.", "A connection request appeared on the TV. Choose “Accept” with your normal remote. This is only needed once.", "Na ekranie pojawiła się prośba o połączenie. Wybierz „Akceptuj” zwykłym pilotem. Trzeba to zrobić tylko raz."),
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
                        Text(f.name, style = T.bodyB)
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
            Spacer(Modifier.height(4.dp))
            Text(L("Televizyonda: Ayarlar → Ağ → Wi-Fi bağlantısı → Gelişmiş ayarlar. Orada IP adresi yazar (örneğin 192.168.1.34).", "On the TV: Settings → Network → Wi-Fi connection → Advanced settings. The IP address is shown there (e.g. 192.168.1.34).", "Na telewizorze: Ustawienia → Sieć → Połączenie Wi-Fi → Ustawienia zaawansowane. Tam jest adres IP (np. 192.168.1.34)."), style = T.small)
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
                KeyCap(Modifier.size(56.dp), tone = if (ok) Tone.ORANGE else Tone.LIGHT, onClick = { if (ok) Tv.connect(Found(manual, "LG televizyon")) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, L("Bağlan", "Connect", "Połącz"), tint = if (ok) Color.White else K.KeyEdge)
                }
            }
        }
        Spacer(Modifier.height(36.dp))
        About(Modifier.fillMaxWidth(), compact = true)
        Spacer(Modifier.height(12.dp))
    }
}

/** Çizgi bir televizyon; arama sırasında ekranında dalgalar, onay beklerken yanıp sönen bir kutu. */
@Composable
private fun TvArt(state: St) {
    val t by rememberInfiniteTransition(label = "tv").animateFloat(0f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Restart), label = "w")
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val w = size.width * 0.62f
        val h = w * 0.58f
        val left = (size.width - w) / 2
        val top = 6.dp.toPx()
        drawRoundRect(K.Dark, Offset(left, top), Size(w, h), CornerRadius(14.dp.toPx()))
        drawRoundRect(K.Pad, Offset(left + 8.dp.toPx(), top + 8.dp.toPx()), Size(w - 16.dp.toPx(), h - 16.dp.toPx()), CornerRadius(8.dp.toPx()))
        // ayak
        drawRoundRect(K.Dark, Offset(size.width / 2 - 40.dp.toPx(), top + h + 6.dp.toPx()), Size(80.dp.toPx(), 6.dp.toPx()), CornerRadius(3.dp.toPx()))
        val cx = size.width / 2
        val cy = top + h / 2
        when (state) {
            St.PROMPT -> {
                val a = if (t < 0.5f) 1f else 0.45f
                drawRoundRect(K.Panel.copy(alpha = a), Offset(cx - 60.dp.toPx(), cy - 22.dp.toPx()), Size(120.dp.toPx(), 44.dp.toPx()), CornerRadius(8.dp.toPx()))
                drawRoundRect(K.Orange.copy(alpha = a), Offset(cx - 30.dp.toPx(), cy + 4.dp.toPx()), Size(60.dp.toPx(), 12.dp.toPx()), CornerRadius(6.dp.toPx()))
            }
            else -> for (i in 0..2) {
                val ph = (t + i / 3f) % 1f
                drawCircle(K.Orange.copy(alpha = (1f - ph) * 0.8f), radius = 8.dp.toPx() + ph * 40.dp.toPx(), center = Offset(cx, cy), style = Stroke(2.dp.toPx()))
            }
        }
    }
}

