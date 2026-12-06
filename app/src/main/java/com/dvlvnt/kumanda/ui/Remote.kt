package com.dvlvnt.kumanda.ui

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dvlvnt.kumanda.net.AppItem
import com.dvlvnt.kumanda.net.St
import com.dvlvnt.kumanda.net.Tv
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Remote() {
    val ctx = LocalContext.current
    val state by Tv.state.collectAsState()
    val vol by Tv.volume.collectAsState()
    val muted by Tv.muted.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var keyboard by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val ready = state == St.READY

    Column(Modifier.fillMaxSize().background(K.Body).safeDrawingPadding().padding(horizontal = 18.dp)) {
        // üst: televizyon adı, durum, güç
        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable { menu = true }) {
                Text(Tv.name, style = T.h, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Dot(if (ready) K.Green else if (state == St.FAIL) K.Red else K.Orange, 7.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (state) {
                            St.READY -> if (vol >= 0) (if (muted) "Bağlı · ses kapalı" else "Bağlı · ses $vol") else "Bağlı"
                            St.FAIL -> "Bağlı değil"
                            else -> "Bağlanıyor"
                        },
                        style = T.small,
                    )
                }
            }
            IconKey(Icons.Rounded.MoreHoriz, "Ayarlar", Modifier.size(46.dp), shape = CircleShape) { menu = true }
            Spacer(Modifier.width(12.dp))
            IconKey(Icons.Rounded.PowerSettingsNew, "Güç", Modifier.size(46.dp), tone = Tone.ORANGE, shape = CircleShape) {
                if (ready) Tv.powerOff() else scope.launch { Tv.wake(ctx) }
            }
        }

        if (!ready) {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(16.dp)).background(K.Panel).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (state == St.FAIL) (if (Tv.canWake) "Televizyon kapalı olabilir. Açmak için turuncu tuşa bas." else "Televizyona ulaşılamadı.")
                    else "Bağlanıyor…",
                    style = T.small.copy(color = K.Ink), modifier = Modifier.weight(1f),
                )
                if (state == St.FAIL) TextButton(onClick = { Tv.connect() }) { Text("Yeniden dene", style = T.bodyB.copy(color = K.Orange)) }
            }
        }

        // sekmeler
        Tabs(tab) { tab = it }
        Spacer(Modifier.height(14.dp))

        Box(Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(tab, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "tab") { t ->
                when (t) {
                    0 -> TouchTab()
                    1 -> KeysTab()
                    else -> AppsTab()
                }
            }
        }

        // alt sabit sıra
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconKey(Icons.AutoMirrored.Rounded.ArrowBack, "Geri", Modifier.weight(1f).height(58.dp), label = "Geri") { Tv.button("BACK") }
            IconKey(Icons.Rounded.Home, "Ana ekran", Modifier.weight(1f).height(58.dp), label = "Ana") { Tv.button("HOME") }
            IconKey(Icons.Rounded.Keyboard, "Klavye", Modifier.weight(1f).height(58.dp), label = "Yaz") { keyboard = true }
            VolumeRocker(Modifier.weight(1.6f).height(58.dp), muted)
        }
    }

    if (keyboard) {
        ModalBottomSheet(
            onDismissRequest = { keyboard = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = K.Panel,
        ) { TypeSheet() }
    }

    if (menu) {
        AlertDialog(
            onDismissRequest = { menu = false },
            containerColor = K.Panel,
            title = { Text(Tv.name, style = T.h) },
            text = {
                Column {
                    Text("Adres: ${Tv.ip ?: "-"}", style = T.body)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (Tv.canWake) "Kapalıyken açabilmek için televizyonda Ayarlar → Genel → Cihazlar → “Mobil ile TV'yi aç” (Wi-Fi ile açma) açık olmalı."
                        else "Bir kez bağlandıktan sonra televizyonu telefondan açabilirsin.",
                        style = T.small,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { menu = false }) { Text("Tamam", style = T.bodyB.copy(color = K.Ink)) } },
            dismissButton = {
                TextButton(onClick = { menu = false; Tv.forget() }) { Text("Başka televizyon", style = T.bodyB.copy(color = K.Red)) }
            },
        )
    }
}

@Composable
private fun Tabs(sel: Int, onSel: (Int) -> Unit) {
    val items = listOf(Icons.Rounded.TouchApp to "Dokunmatik", Icons.Rounded.Tv to "Tuşlar", Icons.Rounded.Apps to "Uygulamalar")
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(K.KeyEdge.copy(alpha = 0.45f)).padding(4.dp)) {
        items.forEachIndexed { i, (ic, label) ->
            val on = i == sel
            Row(
                Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (on) K.Key else Color.Transparent)
                    .clickable { onSel(i) },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(ic, null, tint = if (on) K.Orange else K.Soft, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(label, style = T.bodyB.copy(color = if (on) K.Ink else K.Soft), maxLines = 1)
            }
        }
    }
}

@Composable
private fun VolumeRocker(modifier: Modifier, muted: Boolean) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconKey(Icons.Rounded.Remove, "Sesi kıs", Modifier.weight(1f).fillMaxSize(), tone = Tone.DARK) { Tv.volDown() }
        IconKey(
            if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp, "Sessiz",
            Modifier.weight(0.8f).fillMaxSize(), tone = if (muted) Tone.ORANGE else Tone.DARK,
        ) { Tv.mute() }
        IconKey(Icons.Rounded.Add, "Sesi aç", Modifier.weight(1f).fillMaxSize(), tone = Tone.DARK) { Tv.volUp() }
    }
}

// ------------------------------------------------------------------
// Dokunmatik: imleç, dokun-tıkla, iki parmakla kaydır
// ------------------------------------------------------------------

@Composable
private fun TouchTab() {
    val density = LocalDensity.current.density
    val trail = remember { mutableStateListOf<Offset>() }
    var tick by remember { mutableIntStateOf(0) }
    var clickAt by remember { mutableStateOf<Offset?>(null) }
    LaunchedEffect(Unit) { while (true) { delay(40); if (trail.isNotEmpty()) { trail.removeAt(0); tick++ } } }

    Column {
        Box(
            Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(K.Pad)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val t0 = System.currentTimeMillis()
                        var travel = 0f
                        var two = false
                        var accX = 0f; var accY = 0f; var accS = 0f
                        trail.add(down.position)
                        while (true) {
                            val ev = awaitPointerEvent()
                            val pressed = ev.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break
                            if (pressed.size >= 2) two = true
                            if (two) {
                                val dy = pressed.map { it.positionChange().y }.average().toFloat()
                                accS += dy / density
                                val n = (accS / 6f).toInt()
                                if (n != 0) { Tv.scroll(-n); accS -= n * 6f }
                                travel += abs(dy)
                            } else {
                                val c = pressed[0]
                                val d = c.positionChange()
                                val dist = hypot(d.x, d.y) / density
                                travel += dist
                                // hızlı kaydırınca imleç daha çok gider
                                val gain = 1.4f + (dist / 8f).coerceAtMost(2.2f)
                                accX += d.x / density * gain; accY += d.y / density * gain
                                val ix = accX.roundToInt(); val iy = accY.roundToInt()
                                if (ix != 0 || iy != 0) { Tv.move(ix, iy); accX -= ix; accY -= iy }
                                trail.add(c.position); if (trail.size > 24) trail.removeAt(0)
                            }
                            ev.changes.forEach { it.consume() }
                        }
                        if (!two && travel < 8f && System.currentTimeMillis() - t0 < 260) {
                            Tv.click(); clickAt = down.position
                        }
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                tick.let { }
                // nokta ızgarası
                val step = 22.dp.toPx()
                var y = step
                while (y < size.height) {
                    var x = step
                    while (x < size.width) { drawCircle(Color.White.copy(alpha = 0.07f), 1.4.dp.toPx(), Offset(x, y)); x += step }
                    y += step
                }
                trail.forEachIndexed { i, p ->
                    val k = (i + 1f) / trail.size
                    drawCircle(K.Orange.copy(alpha = 0.5f * k), (4f + 10f * k) * density, p)
                }
                clickAt?.let { drawCircle(K.Orange.copy(alpha = 0.35f), 26.dp.toPx(), it) }
            }
            LaunchedEffect(clickAt) { if (clickAt != null) { delay(220); clickAt = null } }
            Text(
                "Kaydır: imleci gezdir\nDokun: tıkla   ·   İki parmak: sayfayı kaydır",
                style = T.small.copy(color = Color.White.copy(alpha = 0.35f)), textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        MediaRow()
    }
}

@Composable
private fun MediaRow() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        IconKey(Icons.Rounded.FastRewind, "Geri sar", Modifier.weight(1f).height(52.dp)) { Tv.rewind() }
        IconKey(Icons.Rounded.PlayArrow, "Oynat", Modifier.weight(1f).height(52.dp)) { Tv.play() }
        IconKey(Icons.Rounded.Pause, "Duraklat", Modifier.weight(1f).height(52.dp)) { Tv.pause() }
        IconKey(Icons.Rounded.FastForward, "İleri sar", Modifier.weight(1f).height(52.dp)) { Tv.forward() }
    }
}

// ------------------------------------------------------------------
// Tuşlar: yön tuşları, OK, menü, kanal, rakamlar
// ------------------------------------------------------------------

@Composable
private fun KeysTab() {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth(0.86f).aspectRatio(1f).weight(1f, fill = false), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize().clip(CircleShape).background(K.KeyEdge.copy(alpha = 0.5f)))
            Column(Modifier.fillMaxSize().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Arrow(Icons.Rounded.KeyboardArrowUp, "Yukarı", Modifier.weight(1f)) { Tv.button("UP") }
                Row(Modifier.weight(1.1f), verticalAlignment = Alignment.CenterVertically) {
                    Arrow(Icons.Rounded.KeyboardArrowLeft, "Sol", Modifier.weight(1f)) { Tv.button("LEFT") }
                    KeyCap(Modifier.weight(1.1f).aspectRatio(1f), tone = Tone.ORANGE, shape = CircleShape, desc = "Tamam", onClick = { Tv.button("ENTER") }) {
                        Text("OK", style = T.h.copy(color = Color.White))
                    }
                    Arrow(Icons.Rounded.KeyboardArrowRight, "Sağ", Modifier.weight(1f)) { Tv.button("RIGHT") }
                }
                Arrow(Icons.Rounded.KeyboardArrowDown, "Aşağı", Modifier.weight(1f)) { Tv.button("DOWN") }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconKey(Icons.Rounded.Menu, "Ayarlar", Modifier.weight(1f).height(52.dp), label = "Ayarlar") { Tv.button("MENU") }
            KeyCap(Modifier.weight(1f).height(52.dp), desc = "Bilgi", onClick = { Tv.button("INFO") }) { Text("Bilgi", style = T.bodyB) }
            KeyCap(Modifier.weight(1f).height(52.dp), desc = "Kanal yukarı", onClick = { Tv.chUp() }) { Text("K +", style = T.bodyB) }
            KeyCap(Modifier.weight(1f).height(52.dp), desc = "Kanal aşağı", onClick = { Tv.chDown() }) { Text("K −", style = T.bodyB) }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")).forEach { n ->
                KeyCap(Modifier.weight(1f).height(40.dp), shape = RoundedCornerShape(12.dp), desc = n, onClick = { Tv.button(n) }) {
                    Text(n, style = T.bodyB)
                }
            }
        }
    }
}

@Composable
private fun Arrow(icon: ImageVector, desc: String, modifier: Modifier, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        IconKey(icon, desc, Modifier.size(64.dp), shape = CircleShape, onClick = onClick)
    }
}

// ------------------------------------------------------------------
// Uygulamalar + tarayıcıda aç
// ------------------------------------------------------------------

@Composable
private fun AppsTab() {
    val apps by Tv.apps.collectAsState()
    val fg by Tv.foreground.collectAsState()
    var q by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { if (apps.isEmpty()) Tv.loadApps() }

    LazyVerticalGrid(GridCells.Fixed(4), Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item(span = { GridItemSpan(4) }) {
            Column {
                Text("Televizyonda aç", style = T.h)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        q, { q = it }, singleLine = true,
                        placeholder = { Text("Site adresi ya da aranacak kelime", style = T.body.copy(color = K.KeyEdge)) },
                        leadingIcon = { Icon(Icons.Rounded.Language, null, tint = K.Soft) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { Tv.openOrSearch(q); q = "" }),
                        textStyle = T.bodyB, shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = K.Orange, unfocusedBorderColor = K.KeyEdge, focusedContainerColor = K.Key, unfocusedContainerColor = K.Key),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(10.dp))
                    KeyCap(Modifier.size(56.dp), tone = Tone.ORANGE, desc = "Aç", onClick = { Tv.openOrSearch(q); q = "" }) {
                        Text("Aç", style = T.bodyB.copy(color = Color.White))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("İpucu: telefonda bir linki Paylaş → Kumanda ile gönderirsen televizyonda açılır.", style = T.small)
                Spacer(Modifier.height(14.dp))
                Text("Uygulamalar", style = T.h)
            }
        }
        if (apps.isEmpty()) item(span = { GridItemSpan(4) }) {
            Text("Liste yükleniyor…", style = T.small, modifier = Modifier.padding(vertical = 20.dp).clickable { scope.launch { Tv.loadApps() } })
        }
        items(apps, key = { it.id }) { a -> AppTile(a, a.id == fg) }
    }
}

@Composable
private fun AppTile(a: AppItem, active: Boolean) {
    val bmp by produceState<Bitmap?>(null, a.icon) { value = a.icon?.let { Tv.icon(it) } }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { Tv.launch(a.id) }) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp))
                .background(if (active) K.Orange.copy(alpha = 0.18f) else K.Key),
            contentAlignment = Alignment.Center,
        ) {
            val b = bmp
            if (b != null) Image(b.asImageBitmap(), a.title, Modifier.fillMaxSize().padding(8.dp).clip(RoundedCornerShape(12.dp)))
            else Text(a.title.take(1), style = T.title.copy(color = K.Soft))
        }
        Spacer(Modifier.height(4.dp))
        Text(a.title, style = T.key.copy(color = K.Ink), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ------------------------------------------------------------------
// Klavye: yazdıkça televizyona gider
// ------------------------------------------------------------------

@Composable
private fun TypeSheet() {
    var text by remember { mutableStateOf("") }
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { fr.requestFocus() } }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text("Televizyona yaz", style = T.h)
        Spacer(Modifier.height(4.dp))
        Text("Önce televizyonda bir yazı alanı seç (arama kutusu gibi). Burada yazdığın anında oraya gider.", style = T.small)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            text,
            { n ->
                val old = text
                val common = old.commonPrefixWith(n).length
                if (old.length > common) Tv.erase(old.length - common)
                if (n.length > common) Tv.type(n.substring(common))
                text = n
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { Tv.enter() }),
            textStyle = T.bodyB, shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = K.Orange, unfocusedBorderColor = K.KeyEdge, focusedContainerColor = K.Key, unfocusedContainerColor = K.Key),
            modifier = Modifier.fillMaxWidth().focusRequester(fr),
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconKey(Icons.Rounded.Backspace, "Hepsini sil", Modifier.weight(1f).height(52.dp), label = "Temizle") {
                if (text.isNotEmpty()) Tv.erase(text.length); text = ""
            }
            IconKey(Icons.AutoMirrored.Rounded.KeyboardReturn, "Gönder", Modifier.weight(1f).height(52.dp), tone = Tone.ORANGE, label = "Ara / Enter") { Tv.enter() }
        }
    }
}
