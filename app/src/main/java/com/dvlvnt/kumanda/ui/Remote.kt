package com.dvlvnt.kumanda.ui

import com.dvlvnt.kumanda.L
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Input
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.navigationBarsPadding
import com.dvlvnt.kumanda.Idle
import com.dvlvnt.kumanda.Lang
import com.dvlvnt.kumanda.Kiosk
import com.dvlvnt.kumanda.UpdateState
import com.dvlvnt.kumanda.Updater
import com.dvlvnt.kumanda.net.AppItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.dvlvnt.kumanda.net.Channel
import com.dvlvnt.kumanda.net.Input
import com.dvlvnt.kumanda.net.SavedTv
import com.dvlvnt.kumanda.net.St
import com.dvlvnt.kumanda.net.Target
import com.dvlvnt.kumanda.net.Tv
import com.dvlvnt.kumanda.net.TvBrand
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private enum class Sheet { NONE, TYPE, CHANNELS, INPUTS, TVS, MENU, PIN, NEWPIN }

@Composable
fun Remote() {
    val ctx = LocalContext.current
    val state by Tv.state.collectAsState()
    val muted by Tv.muted.collectAsState()
    val vol by Tv.volume.collectAsState()
    val note by Tv.note.collectAsState()
    val brand by Tv.activeBrand.collectAsState()
    val isBeko = brand == TvBrand.BEKO
    var tab by remember(isBeko) { mutableIntStateOf(if (isBeko) 1 else when (Tv.start) { 0 -> 0; 3 -> 2; else -> 1 }) }
    var sheet by remember { mutableStateOf(Sheet.NONE) }
    val scope = rememberCoroutineScope()
    val ready = state == St.READY
    val locked by Idle.locked.collectAsState()
    var headerBottom by remember { mutableStateOf(0f) }
    var aboutFrom by remember { mutableStateOf<Offset?>(null) }

    Box(Modifier.fillMaxSize().background(K.Body)) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp)) {
            Box(Modifier.onGloballyPositioned { headerBottom = it.boundsInRoot().bottom }) {
            Header(
                state,
                isBeko = isBeko,
                onMenu = { sheet = if (Tv.hasPin) Sheet.PIN else Sheet.NEWPIN },
                onSwitchTv = { sheet = Sheet.TVS },
                onLogo = { aboutFrom = it },
            ) {
                if (ready) Tv.powerOff() else scope.launch { if (Tv.canWake) { Tv.say(L("Açılıyor…", "Turning on…", "Włączanie…")); Tv.wake(ctx) } else Tv.connect() }
            }
            }

            // yeni sürüm varsa ana ekranda bildirim kartı (kullanıcı isterse günceller)
            UpdateBanner()

            // kısa kopmalarda uyarı gösterme; birkaç saniye bağlanamazsa göster
            var showBanner by remember { mutableStateOf(false) }
            LaunchedEffect(state) { showBanner = false; if (state != St.READY) { delay(5000); showBanner = true } }
            if (!ready && showBanner) Banner(state)

            if (!isBeko) {
                Tabs(tab) { tab = it }
                Spacer(Modifier.height(12.dp))
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (isBeko) {
                    KeysTab(onChannels = { sheet = Sheet.CHANNELS }, onInputs = { Tv.button("SOURCE") })
                } else {
                    AnimatedContent(tab, transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(80)) }, label = "tab") { t ->
                        when (t) {
                            0 -> TouchTab()
                            1 -> KeysTab(onChannels = { sheet = Sheet.CHANNELS }, onInputs = { sheet = Sheet.INPUTS })
                            else -> AppsTab()
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Dock(muted, vol, onType = { sheet = Sheet.TYPE })
            Spacer(Modifier.height(8.dp))
        }

        // dokunma kilidi: üst bilgi görünür kalır, tuşlar soluklaşır, açmak için kaydırılır
        AnimatedVisibility(locked, enter = fadeIn(tween(250)), exit = fadeOut(tween(150))) {
            LockLayer(headerBottom)
        }

        // Hakkında: televizyon simgesinden büyüyerek açılır
        aboutFrom?.let { from -> AboutPopup(from) { aboutFrom = null } }

        // kısa bilgi
        val n = note
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(n) { if (n != null) { visible = true; delay(1700); visible = false } }
        AnimatedVisibility(
            visible && n != null,
            Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 64.dp),
            enter = slideInVertically { -it } + fadeIn(), exit = slideOutVertically { -it } + fadeOut(),
        ) {
            Text(
                n?.second ?: "", style = T.bodyB.copy(color = Color.White),
                modifier = Modifier.clip(RoundedCornerShape(50)).background(K.Dark).padding(horizontal = 18.dp, vertical = 10.dp),
            )
        }
    }

    when (sheet) {
        Sheet.TYPE -> Bottom({ sheet = Sheet.NONE }) { TypeSheet() }
        Sheet.CHANNELS -> Bottom({ sheet = Sheet.NONE }, drag = false) { ChannelSheet { sheet = Sheet.NONE } }
        Sheet.INPUTS -> Bottom({ sheet = Sheet.NONE }) { InputSheet { sheet = Sheet.NONE } }
        Sheet.TVS -> Bottom({ sheet = Sheet.NONE }) { TvSwitcherSheet { sheet = Sheet.NONE } }
        Sheet.MENU -> MenuDialog(onChangePin = { sheet = Sheet.NEWPIN }, onSwitchTv = { sheet = Sheet.TVS }) { sheet = Sheet.NONE }
        Sheet.PIN -> PinDialog(newPin = false, onCancel = { sheet = Sheet.NONE }) { sheet = Sheet.MENU }
        Sheet.NEWPIN -> PinDialog(newPin = true, onCancel = { sheet = Sheet.NONE }) { sheet = Sheet.MENU }
        Sheet.NONE -> {}
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Bottom(onDismiss: () -> Unit, drag: Boolean = true, content: @Composable () -> Unit) {
    if (!drag) {
        // listeyi kaydırırken yanlışlıkla kapanmasın: sürüklenmeyen pencere
        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().clickable(interactionSource = null, indication = null, onClick = onDismiss), contentAlignment = Alignment.BottomCenter) {
                Column(
                    Modifier.fillMaxWidth().fillMaxHeight(0.82f)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(K.Panel)
                        .clickable(interactionSource = null, indication = null) {}
                        .navigationBarsPadding().padding(top = 18.dp),
                ) { content() }
            }
        }
        return
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = K.Panel,
    ) { content() }
}

@Composable
private fun Header(state: St, isBeko: Boolean, onMenu: () -> Unit, onSwitchTv: () -> Unit, onLogo: (Offset) -> Unit = {}, onPower: () -> Unit) {
    val vol by Tv.volume.collectAsState()
    val muted by Tv.muted.collectAsState()
    val ch by Tv.channel.collectAsState()
    val tvName by Tv.activeName.collectAsState()
    val savedTvs by Tv.saved.collectAsState()
    val upd by Updater.state.collectAsState()
    val hasUpdate = upd is UpdateState.Available || upd is UpdateState.Ready
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        var logoAt by remember { mutableStateOf(Offset.Zero) }
        Box(
            Modifier.size(46.dp).onGloballyPositioned { logoAt = it.boundsInRoot().center }
                .clip(RoundedCornerShape(14.dp)).background(K.Dark).clickable { onLogo(logoAt) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Tv, L("Hakkında", "About", "O aplikacji"), tint = Color.White, modifier = Modifier.size(24.dp))
            Box(Modifier.align(Alignment.BottomEnd).padding(5.dp)) {
                Dot(if (state == St.READY) K.Green else if (state == St.FAIL) K.Red else K.Orange, 8.dp)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(
            Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable(onClick = onSwitchTv).padding(vertical = 2.dp),
        ) {
            val c = ch
            val fg by Tv.foreground.collectAsState()
            val appsList by Tv.apps.collectAsState()
            val isHome = fg.isBlank() || fg == "com.webos.app.home" || fg.contains("launcher", true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f, fill = false)) {
                    when {
                        // canlı yayın: kanal numarası turuncu kutuda, adı büyük
                        state == St.READY && fg == Tv.LIVE && c != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                c.number, style = T.h.copy(color = Color.White, fontSize = 17.sp),
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(K.Orange).padding(horizontal = 8.dp, vertical = 1.dp),
                                maxLines = 1,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(c.name.ifBlank { L("Kanal ${c.number}", "Channel ${c.number}", "Kanał ${c.number}") }, style = T.h.copy(fontSize = 19.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        state == St.READY && isBeko -> Text(tvName.ifBlank { Tv.name }, style = T.h.copy(fontSize = 19.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        // bir uygulama açık: simgesi ve adı (Netflix, YouTube…)
                        state == St.READY && !isHome -> Row(verticalAlignment = Alignment.CenterVertically) {
                            val app = appsList.firstOrNull { it.id == fg }
                            val bmp by produceState(app?.icon?.let { Tv.iconNow(it) }, app?.icon) { if (value == null) value = app?.icon?.let { Tv.icon(it) } }
                            val b = bmp
                            if (b != null) {
                                Image(b.asImageBitmap(), null, Modifier.size(26.dp).clip(RoundedCornerShape(7.dp)))
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(Tv.placeName(Tv.Place(fg, null)) ?: fg, style = T.h.copy(fontSize = 19.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        state == St.READY -> Text(L("Ana ekran", "Home screen", "Ekran główny"), style = T.h.copy(fontSize = 19.sp), maxLines = 1)
                        else -> Text(tvName.ifBlank { Tv.name }, style = T.h, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (savedTvs.size > 1) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.UnfoldMore, L("Televizyon değiştir", "Switch TV", "Zmień telewizor"), tint = K.Soft, modifier = Modifier.size(16.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when (state) {
                        St.READY -> listOfNotNull(
                            if (savedTvs.size > 1) (if (isBeko) "Beko" else "LG") else null,
                            if (vol >= 0) (if (muted) L("Ses kapalı", "Muted", "Wyciszony") else L("Ses $vol", "Volume $vol", "Głośność $vol")) else null,
                        ).joinToString("  ·  ").ifBlank { L("Bağlı", "Connected", "Połączono") }
                        St.FAIL -> L("Bağlı değil", "Not connected", "Brak połączenia")
                        else -> L("Bağlanıyor…", "Connecting…", "Łączenie…")
                    },
                    style = T.small, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(8.dp))
                PhoneBattery()
            }
        }
        Box {
            IconKey(Icons.Rounded.MoreHoriz, L("Ayarlar", "Settings", "Ustawienia"), Modifier.size(46.dp), shape = CircleShape, onClick = onMenu)
            if (hasUpdate) {
                Box(Modifier.align(Alignment.TopEnd).padding(2.dp)) {
                    Dot(K.Orange, 10.dp)
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        IconKey(Icons.Rounded.PowerSettingsNew, L("Güç", "Power", "Zasilanie"), Modifier.size(46.dp), tone = Tone.ORANGE, shape = CircleShape, onClick = onPower)
    }
}

@Composable
private fun Banner(state: St) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(16.dp)).background(K.Panel).padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (Tv.canWake) L("Televizyona bağlanmaya çalışıyorum. Televizyon kapalıysa açmak için turuncu tuşa bas.", "Trying to reach the TV. If it's off, press the orange button to turn it on.", "Próbuję połączyć się z telewizorem. Jeśli jest wyłączony, naciśnij pomarańczowy przycisk.")
            else L("Televizyona bağlanmaya çalışıyorum. Televizyon açık ve aynı Wi-Fi'de mi?", "Trying to reach the TV. Is it on and on the same Wi-Fi?", "Próbuję połączyć się z telewizorem. Czy jest włączony i w tej samej sieci Wi-Fi?"),
            style = T.small.copy(color = K.Ink), modifier = Modifier.weight(1f).padding(vertical = 10.dp),
        )
        if (state == St.FAIL) TextButton(onClick = { Tv.connect() }) { Text(L("Yeniden dene", "Try again", "Spróbuj ponownie"), style = T.bodyB.copy(color = K.Orange)) }
    }
}

@Composable
private fun Tabs(sel: Int, onSel: (Int) -> Unit) {
    val items = listOf(Icons.Rounded.TouchApp to L("Dokunmatik", "Touchpad", "Touchpad"), Icons.Rounded.SmartDisplay to L("Tuşlar", "Buttons", "Przyciski"), Icons.Rounded.Apps to L("Uygulamalar", "Apps", "Aplikacje"))
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(K.KeyEdge.copy(alpha = 0.45f)).padding(4.dp)) {
        items.forEachIndexed { i, (ic, label) ->
            val on = i == sel
            Column(
                Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (on) K.Key else Color.Transparent)
                    .clickable { onSel(i) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
            ) {
                Icon(ic, null, tint = if (on) K.Orange else K.Soft, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(2.dp))
                Text(label, style = T.key.copy(color = if (on) K.Ink else K.Soft, fontSize = 12.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// ------------------------------------------------------------------
// Alt sıra: Geri, Ana, Yaz + büyük ses tuşu
// ------------------------------------------------------------------

@Composable
private fun Dock(muted: Boolean, vol: Int, onType: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val prev by Tv.previous.collectAsState()
        val brand by Tv.activeBrand.collectAsState()
        val isBeko = brand == TvBrand.BEKO
        Row(Modifier.fillMaxWidth().height(58.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconKey(Icons.AutoMirrored.Rounded.ArrowBack, L("Geri", "Back", "Wstecz"), Modifier.weight(1f).fillMaxHeight(), label = L("Geri", "Back", "Wstecz")) { Tv.button("BACK") }
            IconKey(
                Icons.Rounded.Home,
                if (isBeko) L("Menü", "Menu", "Menu") else L("Ana ekran", "Home", "Start"),
                Modifier.weight(1f).fillMaxHeight(),
                label = if (isBeko) L("Menü", "Menu", "Menu") else L("Ana", "Home", "Start"),
            ) { Tv.button(if (isBeko) "MENU" else "HOME") }
            IconKey(
                Icons.Rounded.SwapHoriz, L("Önceki kanal ya da uygulama", "Previous channel or app", "Poprzedni kanał lub aplikacja"),
                Modifier.weight(1f).fillMaxHeight(), tone = if (prev != null) Tone.DARK else Tone.LIGHT, label = L("Önceki", "Last", "Poprz."),
            ) { Tv.goPrevious() }
            if (isBeko) {
                IconKey(Icons.Rounded.Close, L("Çıkış", "Exit", "Wyjdź"), Modifier.weight(1f).fillMaxHeight(), label = L("Çıkış", "Exit", "Wyjdź")) { Tv.button("EXIT") }
            } else {
                IconKey(Icons.Rounded.Keyboard, L("Yaz", "Type", "Pisz"), Modifier.weight(1f).fillMaxHeight(), label = L("Yaz", "Type", "Pisz"), onClick = onType)
            }
        }
        VolumePill(Modifier.fillMaxWidth().height(68.dp), muted, vol)
    }
}

/** Simge ve yazı yan yana: dar ekranda da sığar. */
@Composable
private fun WideKey(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    KeyCap(modifier, desc = label, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = K.Ink, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = T.bodyB.copy(fontSize = if (label.length > 6) 12.sp else 14.sp), maxLines = 1, softWrap = false)
        }
    }
}

/** Büyük ses tuşu: solda kıs, ortada seviye ve sessiz, sağda aç. */
@Composable
private fun VolumePill(modifier: Modifier, muted: Boolean, vol: Int) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KeyCap(Modifier.weight(1f).fillMaxHeight(), tone = Tone.DARK, shape = RoundedCornerShape(20.dp), desc = L("Sesi kıs", "Volume down", "Ciszej"), repeat = true, onClick = { Tv.volDown() }) {
            Icon(Icons.Rounded.Remove, L("Sesi kıs", "Volume down", "Ciszej"), tint = Color.White, modifier = Modifier.size(34.dp))
        }
        KeyCap(
            Modifier.weight(1.15f).fillMaxHeight(), tone = if (muted) Tone.ORANGE else Tone.DARK,
            shape = RoundedCornerShape(20.dp), desc = L("Sessiz", "Mute", "Wycisz"), onClick = { Tv.mute() },
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp, null,
                    tint = Color.White, modifier = Modifier.size(26.dp),
                )
                Spacer(Modifier.height(4.dp))
                if (muted) Text(L("Sessiz", "Mute", "Wycisz"), style = T.key.copy(color = Color.White))
                else Canvas(Modifier.width(54.dp).height(5.dp)) {
                    drawRoundRect(Color.White.copy(alpha = 0.2f), cornerRadius = CornerRadius(3.dp.toPx()))
                    if (vol >= 0) drawRoundRect(
                        K.Orange, size = Size(size.width * (vol.coerceIn(0, 100) / 100f).coerceAtLeast(0.05f), size.height),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )
                }
                if (!muted && vol >= 0) Text("$vol", style = T.key.copy(color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp))
            }
        }
        KeyCap(Modifier.weight(1f).fillMaxHeight(), tone = Tone.DARK, shape = RoundedCornerShape(20.dp), desc = L("Sesi aç", "Volume up", "Głośniej"), repeat = true, onClick = { Tv.volUp() }) {
            Icon(Icons.Rounded.Add, L("Sesi aç", "Volume up", "Głośniej"), tint = Color.White, modifier = Modifier.size(34.dp))
        }
    }
}

// ------------------------------------------------------------------
// Dokunmatik: imleç, dokun-tıkla, iki parmakla kaydır
// ------------------------------------------------------------------

@Composable
private fun TouchTab() {
    val density = LocalDensity.current.density
    val trail = remember { mutableStateListOf<Offset>() }
    var clickAt by remember { mutableStateOf<Offset?>(null) }
    LaunchedEffect(Unit) { while (true) { delay(40); if (trail.isNotEmpty()) trail.removeAt(0) } }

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
                L("Kaydır: imleci gezdir\nDokun: tıkla   ·   İki parmak: sayfayı kaydır", "Swipe: move the pointer\nTap: click   ·   Two fingers: scroll", "Przesuń: ruch kursora\nDotknij: kliknij   ·   Dwa palce: przewijanie"),
                style = T.small.copy(color = Color.White.copy(alpha = 0.35f)), textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        MediaRow()
    }
}

@Composable
private fun MediaRow() {
    Row(Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconKey(Icons.Rounded.FastRewind, L("Geri sar", "Rewind", "Przewiń do tyłu"), Modifier.weight(1f).fillMaxHeight(), repeat = true) { Tv.rewind() }
        IconKey(Icons.Rounded.PlayArrow, L("Oynat", "Play", "Odtwórz"), Modifier.weight(1f).fillMaxHeight()) { Tv.play() }
        IconKey(Icons.Rounded.Pause, L("Duraklat", "Pause", "Pauza"), Modifier.weight(1f).fillMaxHeight()) { Tv.pause() }
        IconKey(Icons.Rounded.FastForward, L("İleri sar", "Fast forward", "Przewiń do przodu"), Modifier.weight(1f).fillMaxHeight(), repeat = true) { Tv.forward() }
    }
}

// ------------------------------------------------------------------
// Tuşlar: yön tuşları, rakamlar, kanal tuşu
// ------------------------------------------------------------------

@Composable
private fun KeysTab(onChannels: () -> Unit, onInputs: () -> Unit) {
    val ch by Tv.channel.collectAsState()
    val favs by Tv.favorites.collectAsState()
    val brand by Tv.activeBrand.collectAsState()
    val isBeko = brand == TvBrand.BEKO
    var typed by remember { mutableStateOf("") }
    var mode by remember { mutableIntStateOf(if (Tv.start == 1) 0 else 1) } // 0 yön tuşları, 1 rakamlar
    LaunchedEffect(typed) {
        if (typed.isNotEmpty()) { delay(1600); Tv.openChannelNumber(typed); typed = "" }
    }

    // sayfa kaymaz: her şey eldeki yüksekliğe sığacak şekilde ölçülür
    Column(Modifier.fillMaxSize()) {
        if (favs.isNotEmpty()) {
            LazyRow(
                Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(favs, key = { it.id }) { f ->
                    val on = ch?.id == f.id || (f.number.isNotBlank() && ch?.number == f.number)
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (on) K.Orange else K.Key)
                            .clickable { Tv.openChannel(f) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(f.number, style = T.key.copy(color = if (on) Color.White else K.Orange, fontSize = 12.sp))
                        if (f.name.isNotBlank()) {
                            Spacer(Modifier.width(5.dp))
                            Text(f.name, style = T.key.copy(color = if (on) Color.White else K.Ink, fontSize = 12.sp), maxLines = 1)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(12.dp)).background(K.KeyEdge.copy(alpha = 0.35f)).padding(3.dp)) {
            listOf(L("Yön tuşları", "Arrows", "Strzałki"), L("Rakamlar ve kanal", "Numbers & channel", "Cyfry i kanał")).forEachIndexed { i, l ->
                val on = mode == i
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(if (on) K.Key else Color.Transparent).clickable { mode = i },
                    contentAlignment = Alignment.Center,
                ) { Text(l, style = T.key.copy(color = if (on) K.Ink else K.Soft, fontSize = 13.sp)) }
            }
        }
        Spacer(Modifier.height(8.dp))

        if (mode == 0) {
            Box(Modifier.weight(1f).fillMaxWidth()) { DPad() }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().height(if (isBeko) 48.dp else 54.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconKey(Icons.Rounded.Settings, L("Ayarlar", "Settings", "Ustawienia"), Modifier.weight(1f).fillMaxHeight(), label = L("Ayarlar", "Settings", "Ustawienia")) { Tv.button(if (isBeko) "TOOLS" else "MENU") }
                IconKey(Icons.Rounded.Info, L("Bilgi", "Info", "Info"), Modifier.weight(1f).fillMaxHeight(), label = L("Bilgi", "Info", "Info")) { Tv.button("INFO") }
                IconKey(Icons.Rounded.FormatListNumbered, L("Kanal listesi", "Channel list", "Lista kanałów"), Modifier.weight(1f).fillMaxHeight(), label = L("Kanallar", "Channels", "Kanały"), onClick = onChannels)
                IconKey(Icons.Rounded.Input, L("Giriş", "Input", "Źródło"), Modifier.weight(1f).fillMaxHeight(), label = L("Giriş", "Input", "Źródło"), onClick = onInputs)
            }
            if (isBeko) {
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth().height(34.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "GUIDE" to L("Rehber", "Guide", "EPG"),
                        "SUBTITLE" to L("Altyazı", "Sub", "Napisy"),
                        "LANGUAGE" to L("Dil", "Lang", "Język"),
                        "FAV" to L("Favori", "Fav", "Ulub."),
                    ).forEach { (code, lbl) ->
                        KeyCap(Modifier.weight(1f).fillMaxHeight(), shape = RoundedCornerShape(10.dp), desc = lbl, onClick = { Tv.button(code) }) {
                            Text(lbl, style = T.key.copy(color = K.Ink, fontSize = 11.sp), maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth().height(22.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "RED" to Color(0xFFD93829),
                        "GREEN" to Color(0xFF2E9E4F),
                        "YELLOW" to Color(0xFFE0B022),
                        "BLUE" to Color(0xFF2B6FD6),
                    ).forEach { (code, col) ->
                        Box(
                            Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(col).clickable { Tv.button(code) },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth().height(44.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconKey(Icons.Rounded.FastRewind, L("Geri sar", "Rewind", "Przewiń do tyłu"), Modifier.weight(1f).fillMaxHeight(), repeat = true) { Tv.rewind() }
                    IconKey(Icons.Rounded.PlayArrow, L("Oynat", "Play", "Odtwórz"), Modifier.weight(1f).fillMaxHeight()) { Tv.play() }
                    IconKey(Icons.Rounded.Pause, L("Duraklat", "Pause", "Pauza"), Modifier.weight(1f).fillMaxHeight()) { Tv.pause() }
                    IconKey(Icons.Rounded.FastForward, L("İleri sar", "Fast forward", "Przewiń do przodu"), Modifier.weight(1f).fillMaxHeight(), repeat = true) { Tv.forward() }
                }
            }
        } else {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(3f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("sil", "0", "git")).forEach { row ->
                        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { k ->
                                val m = Modifier.weight(1f).fillMaxHeight()
                                when (k) {
                                    "sil" -> IconKey(Icons.Rounded.Backspace, L("Sil", "Delete", "Usuń"), m) { typed = typed.dropLast(1) }
                                    "git" -> KeyCap(m, tone = if (typed.isNotEmpty()) Tone.ORANGE else Tone.LIGHT, desc = L("Kanala git", "Go to channel", "Przejdź do kanału"), onClick = {
                                        if (typed.isNotEmpty()) { Tv.openChannelNumber(typed); typed = "" } else Tv.button("ENTER")
                                    }) { Text(L("Git", "Go", "Idź"), style = T.h.copy(color = if (typed.isNotEmpty()) Color.White else K.Ink)) }
                                    else -> KeyCap(m, desc = k, onClick = { if (typed.length < 4) typed += k }) {
                                        Text(k, style = T.title.copy(fontSize = 28.sp))
                                    }
                                }
                            }
                        }
                    }
                }
                Column(Modifier.weight(1.05f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChannelRocker(Modifier.weight(1f).fillMaxWidth(), typed.ifEmpty { ch?.number ?: "" }, typed.isNotEmpty())
                    IconKey(Icons.Rounded.FormatListNumbered, L("Kanal listesi", "Channel list", "Lista kanałów"), Modifier.fillMaxWidth().height(50.dp), label = L("Kanallar", "Channels", "Kanały"), onClick = onChannels)
                    IconKey(Icons.Rounded.Info, L("Bilgi", "Info", "Info"), Modifier.fillMaxWidth().height(50.dp), label = L("Bilgi", "Info", "Info")) { Tv.button("INFO") }
                }
            }
        }
    }
}

/** Dikey kanal tuşu: üstte yukarı, ortada şu anki kanal (dokununca liste), altta aşağı. */
@Composable
private fun ChannelRocker(modifier: Modifier, shown: String, typing: Boolean) {
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(K.Dark)) {
        val haptic = LocalHapticFeedback.current
        val upSrc = remember { MutableInteractionSource() }
        val downSrc = remember { MutableInteractionSource() }
        val upOn by upSrc.collectIsPressedAsState()
        val downOn by downSrc.collectIsPressedAsState()
        // kanal değişmesi zaman aldığı için basılı tutunca daha yavaş tekrar eder
        Box(
            Modifier.weight(1f).fillMaxWidth().background(if (upOn) Color.White.copy(alpha = 0.10f) else Color.Transparent)
                .holdRepeat(upSrc, first = 500, every = 450) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); Tv.chUp() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.KeyboardArrowUp, L("Kanal yukarı", "Channel up", "Kanał w górę"), tint = Color.White, modifier = Modifier.size(36.dp))
        }
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(L("KANAL", "CHANNEL", "KANAŁ"), style = T.key.copy(color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp))
            Text(
                shown.ifEmpty { "–" },
                style = T.title.copy(color = if (typing) K.Orange else Color.White, fontSize = 24.sp),
                maxLines = 1,
            )
        }
        Box(
            Modifier.weight(1f).fillMaxWidth().background(if (downOn) Color.White.copy(alpha = 0.10f) else Color.Transparent)
                .holdRepeat(downSrc, first = 500, every = 450) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); Tv.chDown() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.KeyboardArrowDown, L("Kanal aşağı", "Channel down", "Kanał w dół"), tint = Color.White, modifier = Modifier.size(36.dp))
        }
    }
}

@Composable
private fun DPad() {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val d = minOf(maxWidth * 0.9f, maxHeight, 300.dp)
        Box(Modifier.size(d).clip(CircleShape).background(K.KeyEdge.copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
            val k = d * 0.26f
            Box(Modifier.align(Alignment.TopCenter).padding(top = 8.dp)) { IconKey(Icons.Rounded.KeyboardArrowUp, L("Yukarı", "Up", "Góra"), Modifier.size(k), shape = CircleShape, repeat = true) { Tv.button("UP") } }
            Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)) { IconKey(Icons.Rounded.KeyboardArrowDown, L("Aşağı", "Down", "Dół"), Modifier.size(k), shape = CircleShape, repeat = true) { Tv.button("DOWN") } }
            Box(Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) { IconKey(Icons.Rounded.KeyboardArrowLeft, L("Sol", "Left", "Lewo"), Modifier.size(k), shape = CircleShape, repeat = true) { Tv.button("LEFT") } }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) { IconKey(Icons.Rounded.KeyboardArrowRight, L("Sağ", "Right", "Prawo"), Modifier.size(k), shape = CircleShape, repeat = true) { Tv.button("RIGHT") } }
            KeyCap(Modifier.size(d * 0.34f), tone = Tone.ORANGE, shape = CircleShape, desc = L("Tamam", "OK", "OK"), onClick = { Tv.button("ENTER") }) {
                Text("OK", style = T.h.copy(color = Color.White, fontSize = 20.sp))
            }
        }
    }
}

@Composable
private fun ChannelSheet(onClose: () -> Unit) {
    val cached by Tv.channelList.collectAsState()
    var loaded by remember { mutableStateOf(cached.isNotEmpty()) }
    LaunchedEffect(Unit) { Tv.channels(); loaded = true }
    val list: List<Channel>? = if (cached.isEmpty() && !loaded) null else cached
    val cur by Tv.channel.collectAsState()
    val favs by Tv.favorites.collectAsState()
    var q by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(L("Kanallar", "Channels", "Kanały"), style = T.h, modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, L("Kapat", "Close", "Zamknij"), tint = K.Ink) }
        }
        Spacer(Modifier.height(10.dp))
        Field(q, { q = it }, L("Kanal adı ya da numarası", "Channel name or number", "Nazwa lub numer kanału"), Icons.Rounded.Search)
        Spacer(Modifier.height(10.dp))
        val l = list
        when {
            l == null -> Text(L("Yükleniyor…", "Loading…", "Ładowanie…"), style = T.small, modifier = Modifier.padding(vertical = 24.dp))
            l.isEmpty() -> Text(L("Kanal listesi alınamadı. Televizyonda yayın açık değilse (örneğin bir uygulama açıksa) liste boş gelebilir.", "Couldn't get the channel list. If live TV isn't on (for example an app is open), the list may be empty.", "Nie udało się pobrać listy kanałów. Jeśli telewizja nie jest włączona (np. otwarta jest aplikacja), lista może być pusta."), style = T.small, modifier = Modifier.padding(vertical = 24.dp))
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(l.filter { q.isBlank() || it.name.contains(q, true) || it.number.startsWith(q) }, key = { it.id }) { c ->
                    val on = c.id == cur?.id
                    val isFav = favs.any { it.id == c.id || (c.number.isNotBlank() && it.number == c.number) }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (on) K.Orange.copy(alpha = 0.12f) else Color.Transparent)
                            .clickable { Tv.openChannel(c); onClose() }.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(c.number, style = T.bodyB.copy(color = if (on) K.Orange else K.Soft), modifier = Modifier.width(52.dp))
                        Text(c.name, style = T.bodyB, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = { Tv.toggleFavorite(c) }) {
                            Icon(
                                if (isFav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                L("Favori", "Favorite", "Ulubiony"),
                                tint = if (isFav) K.Orange else K.Soft.copy(alpha = 0.5f),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvSwitcherSheet(onClose: () -> Unit) {
    val saved by Tv.saved.collectAsState()
    val curIp = Tv.ip
    val curBrand by Tv.activeBrand.collectAsState()
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text(L("Televizyonlar", "TVs", "Telewizory"), style = T.h)
        Spacer(Modifier.height(4.dp))
        Text(
            L("Kayıtlı televizyonlar arasında tek dokunuşla geçiş yapabilirsin.", "Switch between saved TVs with one tap.", "Przełączaj się między zapisanymi telewizorami jednym dotknięciem."),
            style = T.small,
        )
        Spacer(Modifier.height(12.dp))
        saved.forEach { tv ->
            val active = tv.ip == curIp && tv.brand == curBrand
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (active) K.Orange.copy(alpha = 0.14f) else K.Key)
                    .clickable {
                        if (!active) Tv.switchTo(tv)
                        onClose()
                    }
                    .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(if (active) K.Orange else K.Dark), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Tv, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tv.name, style = T.bodyB, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (tv.brand == TvBrand.BEKO) "Beko" else "LG",
                            style = T.key.copy(color = Color.White, fontSize = 10.sp),
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(if (tv.brand == TvBrand.BEKO) K.Orange else K.Dark).padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                    Text(tv.ip, style = T.small)
                }
                if (active) {
                    Icon(Icons.Rounded.Check, null, tint = K.Orange, modifier = Modifier.padding(horizontal = 8.dp).size(22.dp))
                } else {
                    IconButton(onClick = { Tv.removeSaved(tv.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, L("Sil", "Remove", "Usuń"), tint = K.Soft, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        KeyCap(
            Modifier.fillMaxWidth().height(50.dp),
            tone = Tone.DARK,
            shape = RoundedCornerShape(16.dp),
            desc = L("Yeni televizyon ekle", "Add another TV", "Dodaj kolejny telewizor"),
            onClick = { onClose(); Tv.startAddTv() },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(L("Yeni televizyon ekle", "Add another TV", "Dodaj kolejny telewizor"), style = T.bodyB.copy(color = Color.White))
            }
        }
    }
}

@Composable
private fun InputSheet(onClose: () -> Unit) {
    val list by produceState<List<Input>?>(null) { value = Tv.inputs() }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Text(L("Giriş kaynağı", "Input source", "Źródło sygnału"), style = T.h)
        Spacer(Modifier.height(10.dp))
        val l = list
        if (l == null) Text(L("Yükleniyor…", "Loading…", "Ładowanie…"), style = T.small)
        else l.forEach { i ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { Tv.switchInput(i); onClose() }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Dot(if (i.connected) K.Green else K.KeyEdge)
                Spacer(Modifier.width(12.dp))
                Text(i.label, style = T.bodyB, modifier = Modifier.weight(1f))
                if (!i.connected) Text(L("bağlı değil", "not connected", "niepodłączone"), style = T.small)
            }
        }
    }
}

// ------------------------------------------------------------------
// Aç: link, arama, son açılanlar, uygulamalar
// ------------------------------------------------------------------

private fun clip(ctx: Context): String? = runCatching {
    val cm = ctx.getSystemService(ClipboardManager::class.java)
    cm.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString()?.trim()
}.getOrNull()?.takeIf { it.isNotBlank() && it.length < 2000 }

@Composable
private fun AppsTab() {
    val ctx = LocalContext.current
    val apps by Tv.apps.collectAsState()
    val fg by Tv.foreground.collectAsState()
    val recent by Tv.recent.collectAsState()
    var q by remember { mutableStateOf("") }
    var phase by remember { mutableIntStateOf(0) } // 0 bekliyor, 1 gönderiliyor, 2 açıldı, 3 olmadı
    val busy = phase == 1
    val scope = rememberCoroutineScope()
    var clipText by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        scope.launch { Tv.loadApps() }
        clipText = clip(ctx)?.takeIf { Tv.target(it) !is Target.Search && it !in Tv.recent.value }
    }
    val kb = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    fun go(text: String) {
        kb?.hide(); focus.clearFocus()
        if (busy || text.isBlank()) return
        q = text
        phase = 1
        scope.launch {
            val started = System.currentTimeMillis()
            val ok = Tv.open(text, quiet = true)
            // gönderim animasyonu en az bir an görünsün
            val wait = 700 - (System.currentTimeMillis() - started)
            if (wait > 0) delay(wait)
            phase = if (ok) 2 else 3
            delay(4000)
            if (phase == 2 || phase == 3) phase = 0
        }
    }
    val edge by animateColorAsState(
        when (phase) { 1 -> K.Orange; 2 -> K.Green; 3 -> K.Red; else -> Color.Transparent }, tween(300), label = "edge",
    )

    LazyVerticalGrid(
        GridCells.Adaptive(82.dp), Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 8.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(K.Panel)
                    .border(2.dp, edge, RoundedCornerShape(22.dp)).padding(16.dp),
            ) {
                Text(L("Televizyonda aç", "Open on TV", "Otwórz na telewizorze"), style = T.h)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        Field(q, { q = it; if (phase != 1) phase = 0 }, L("Link yapıştır ya da ara", "Paste a link or search", "Wklej link lub szukaj"), Icons.Rounded.Language, onGo = { go(q) }) {
                            if (q.isEmpty()) IconButton(onClick = { clip(ctx)?.let { q = it } }) { Icon(Icons.Rounded.ContentPaste, L("Yapıştır", "Paste", "Wklej"), tint = K.Soft) }
                            else IconButton(onClick = { q = ""; phase = 0 }) { Icon(Icons.Rounded.Close, L("Temizle", "Clear", "Wyczyść"), tint = K.Soft) }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    val can = q.isNotBlank()
                    KeyCap(
                        Modifier.size(56.dp),
                        tone = when { phase == 2 -> Tone.GREEN; phase == 3 -> Tone.RED; can -> Tone.ORANGE; else -> Tone.LIGHT },
                        desc = L("Aç", "Open", "Otwórz"), onClick = { go(q) },
                    ) {
                        AnimatedContent(phase, transitionSpec = { (scaleIn() + fadeIn()) togetherWith fadeOut() }, label = "btn") { ph ->
                            when (ph) {
                                1 -> CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 3.dp)
                                2 -> Icon(Icons.Rounded.Check, L("Açıldı", "Opened", "Otwarto"), tint = Color.White, modifier = Modifier.size(30.dp))
                                3 -> Icon(Icons.Rounded.Close, L("Olmadı", "Failed", "Nie udało się"), tint = Color.White, modifier = Modifier.size(28.dp))
                                else -> Text(L("Aç", "Open", "Otwórz"), style = T.bodyB.copy(color = if (can) Color.White else K.KeyEdge))
                            }
                        }
                    }
                }
                // durum: gönderiliyor / açıldı / olmadı; yoksa ne olacağını önceden söyle
                val tg = Tv.target(q)
                if (phase == 1) {
                    Spacer(Modifier.height(12.dp))
                    Text(L("Televizyona gönderiliyor…", "Sending to the TV…", "Wysyłanie do telewizora…"), style = T.bodyB.copy(color = K.Orange))
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)), color = K.Orange, trackColor = K.KeyEdge.copy(alpha = 0.5f))
                } else if (phase == 2 || phase == 3) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(26.dp).clip(CircleShape).background(if (phase == 2) K.Green else K.Red), contentAlignment = Alignment.Center) {
                            Icon(if (phase == 2) Icons.Rounded.Check else Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                if (phase == 2) when (tg) { is Target.Video -> L("YouTube'da açıldı", "Opened in YouTube", "Otwarto w YouTube"); is Target.Netflix -> L("Netflix'te açıldı", "Opened in Netflix", "Otwarto w Netflix"); is Target.Search -> L("Arama açıldı", "Search opened", "Otwarto wyszukiwanie"); else -> L("Televizyonda açıldı", "Opened on the TV", "Otwarto na telewizorze") }
                                else L("Açılamadı", "Couldn't open", "Nie udało się otworzyć"),
                                style = T.bodyB.copy(color = if (phase == 2) K.Green else K.Red),
                            )
                            Text(
                                if (phase == 2) L("Televizyon ekranına bak", "Look at the TV screen", "Spójrz na ekran telewizora") else L("Televizyon açık ve bağlı mı? Tekrar dene.", "Is the TV on and connected? Try again.", "Czy telewizor jest włączony i połączony? Spróbuj ponownie."),
                                style = T.small,
                            )
                        }
                    }
                } else if (tg != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            when (tg) { is Target.Video -> Icons.Rounded.SmartDisplay; is Target.Search -> Icons.Rounded.Search; else -> Icons.Rounded.Language },
                            null, tint = K.Orange, modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when (tg) {
                                is Target.Video -> L("YouTube uygulamasında açılacak", "Will open in the YouTube app", "Otworzy się w aplikacji YouTube")
                                is Target.Netflix -> L("Netflix uygulamasında açılacak", "Will open in the Netflix app", "Otworzy się w aplikacji Netflix")
                                is Target.Search -> L("Google'da aranacak: “${tg.query}”", "Will search Google for “${tg.query}”", "Wyszuka w Google: „${tg.query}”")
                                is Target.Site -> L("Tarayıcıda açılacak: ${tg.host}", "Will open in the browser: ${tg.host}", "Otworzy się w przeglądarce: ${tg.host}")
                            },
                            style = T.small.copy(color = K.Ink), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                val c = clipText
                if (q.isEmpty() && c != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(K.Orange.copy(alpha = 0.1f))
                            .clickable { clipText = null; go(c) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.ContentPaste, null, tint = K.Orange, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(L("Kopyaladığın linki aç", "Open the link you copied", "Otwórz skopiowany link"), style = T.bodyB)
                            Text(c, style = T.small, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (recent.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(L("Son açılanlar", "Recently opened", "Ostatnio otwierane"), style = T.small)
                    Spacer(Modifier.height(4.dp))
                    recent.take(5).forEach { r ->
                        val t = Tv.target(r)
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { go(r) }.padding(start = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.History, null, tint = K.Soft, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                when (t) { is Target.Site -> t.host; is Target.Video -> L("YouTube videosu", "YouTube video", "Film YouTube"); is Target.Netflix -> "Netflix"; is Target.Search -> t.query; null -> r },
                                style = T.bodyB, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = { Tv.forgetRecent(r) }) { Icon(Icons.Rounded.Close, L("Listeden kaldır", "Remove from list", "Usuń z listy"), tint = K.KeyEdge, modifier = Modifier.size(18.dp)) }
                        }
                    }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) { Text(L("Uygulamalar", "Apps", "Aplikacje"), style = T.h, modifier = Modifier.padding(top = 6.dp)) }
        if (apps.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
            Text(L("Liste yükleniyor…", "Loading list…", "Ładowanie listy…"), style = T.small, modifier = Modifier.padding(vertical = 20.dp).clickable { scope.launch { Tv.loadApps() } })
        }
        items(apps, key = { it.id }) { a -> AppTile(a, a.id == fg) }
    }
}

@Composable
private fun Field(
    value: String,
    onChange: (String) -> Unit,
    hint: String,
    icon: ImageVector,
    onGo: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value, onChange, singleLine = true,
        placeholder = { Text(hint, style = T.body.copy(color = K.Soft.copy(alpha = 0.6f)), maxLines = 1) },
        leadingIcon = { Icon(icon, null, tint = K.Soft) },
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = if (onGo != null) ImeAction.Go else ImeAction.Search),
        keyboardActions = KeyboardActions(onGo = { onGo?.invoke() }),
        textStyle = T.bodyB, shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = K.Orange, unfocusedBorderColor = K.KeyEdge, focusedContainerColor = K.Key, unfocusedContainerColor = K.Key),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AppTile(a: AppItem, active: Boolean) {
    val bmp by produceState(a.icon?.let { Tv.iconNow(it) }, a.icon) { if (value == null) value = a.icon?.let { Tv.icon(it) } }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable { Tv.launch(a.id) }) {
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
// Klavye ve menü
// ------------------------------------------------------------------

@Composable
private fun TypeSheet() {
    val fg by Tv.foreground.collectAsState()
    val netflix = fg.contains("netflix", true)
    var text by remember { mutableStateOf("") }
    var phase by remember { mutableIntStateOf(0) } // Netflix araması: 0, 1 gönderiliyor, 2 oldu, 3 olmadı
    val fr = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val kb = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { runCatching { fr.requestFocus() } }
    fun netflixGo() {
        if (text.isBlank() || phase == 1) return
        kb?.hide()
        phase = 1
        scope.launch { phase = if (Tv.netflixSearch(text)) 2 else 3; delay(3500); if (phase != 1) phase = 0 }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (netflix) {
                Text("N", style = T.h.copy(color = Color.White), modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFE50914)).padding(horizontal = 8.dp))
                Spacer(Modifier.width(10.dp))
            }
            Text(if (netflix) L("Netflix'te ara", "Search Netflix", "Szukaj w Netflix") else L("Televizyona yaz", "Type on the TV", "Pisz na telewizorze"), style = T.h)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            if (netflix) L("Netflix kendi ekran klavyesini kullanıyor, oraya harf harf yazmak zor. Aradığını burada yaz, “Netflix'te ara”ya bas; Netflix sonuçlarla açılır.", "Netflix uses its own on-screen keyboard, typing there letter by letter is slow. Type here and press “Search Netflix”; Netflix opens with the results.", "Netflix ma własną klawiaturę ekranową, pisanie litera po literze jest wolne. Wpisz tutaj i naciśnij „Szukaj w Netflix”; Netflix otworzy się z wynikami.")
            else L("Önce televizyonda bir yazı alanı seç (arama kutusu gibi). Burada yazdığın anında oraya gider.", "First select a text field on the TV (like a search box). What you type here appears there instantly.", "Najpierw wybierz pole tekstowe na telewizorze (np. wyszukiwarkę). To, co tu wpiszesz, od razu tam się pojawi."),
            style = T.small,
        )
        Spacer(Modifier.height(12.dp))
        BasicTextField(
            text,
            { n ->
                if (!netflix) {
                    val old = text
                    val common = old.commonPrefixWith(n).length
                    if (old.length > common) Tv.erase(old.length - common)
                    if (n.length > common) Tv.type(n.substring(common))
                }
                text = n
                if (phase != 1) phase = 0
            },
            singleLine = true,
            textStyle = T.title.copy(fontSize = 22.sp),
            cursorBrush = SolidColor(K.Orange),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { if (netflix) netflixGo() else Tv.enter() }),
            modifier = Modifier.fillMaxWidth().focusRequester(fr).clip(RoundedCornerShape(16.dp)).background(K.Key).padding(16.dp),
            decorationBox = { inner ->
                Box { if (text.isEmpty()) Text(if (netflix) L("Film ya da dizi adı", "Movie or series title", "Tytuł filmu lub serialu") else L("Yazmaya başla", "Start typing", "Zacznij pisać"), style = T.title.copy(fontSize = 22.sp, color = K.KeyEdge)); inner() }
            },
        )
        if (phase != 0) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (phase) {
                    1 -> CircularProgressIndicator(Modifier.size(18.dp), color = K.Orange, strokeWidth = 2.dp)
                    else -> Icon(if (phase == 2) Icons.Rounded.Check else Icons.Rounded.Close, null, tint = if (phase == 2) K.Green else K.Red, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    when (phase) { 1 -> L("Netflix'e gönderiliyor…", "Sending to Netflix…", "Wysyłanie do Netflix…"); 2 -> L("Netflix'te arandı, televizyona bak", "Searched in Netflix, look at the TV", "Wyszukano w Netflix, spójrz na telewizor"); else -> L("Netflix kabul etmedi", "Netflix didn't accept it", "Netflix nie przyjął wyszukiwania") },
                    style = T.bodyB.copy(color = when (phase) { 2 -> K.Green; 3 -> K.Red; else -> K.Orange }),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.height(54.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconKey(Icons.Rounded.Backspace, L("Hepsini sil", "Delete all", "Usuń wszystko"), Modifier.weight(1f).fillMaxHeight(), label = L("Temizle", "Clear", "Wyczyść")) {
                if (text.isNotEmpty() && !netflix) Tv.erase(text.length); text = ""; phase = 0
            }
            if (netflix) KeyCap(Modifier.weight(1.4f).fillMaxHeight(), tone = Tone.RED, desc = L("Netflix'te ara", "Search Netflix", "Szukaj w Netflix"), onClick = { netflixGo() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L("Netflix'te ara", "Search Netflix", "Szukaj w Netflix"), style = T.bodyB.copy(color = Color.White))
                }
            }
            else IconKey(Icons.AutoMirrored.Rounded.KeyboardReturn, L("Gönder", "Send", "Wyślij"), Modifier.weight(1f).fillMaxHeight(), tone = Tone.ORANGE, label = L("Ara / Enter", "Search / Enter", "Szukaj / Enter")) { Tv.enter() }
        }
        if (!netflix) {
            Spacer(Modifier.height(10.dp))
            Text(
                L("Netflix'te mi arayacaksın? Yaz ve buraya dokun", "Searching Netflix? Type and tap here", "Szukasz w Netflix? Wpisz i dotknij tutaj"),
                style = T.bodyB.copy(color = Color(0xFFB20710), fontSize = 14.sp),
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { netflixGo() }.padding(vertical = 6.dp),
            )
        }
    }
}

/** Telefonun pil durumu (kumanda olarak kullanılan telefonun şarjı bitmesin diye). */
@Composable
fun PhoneBattery(color: Color = K.Soft) {
    val ctx = LocalContext.current
    val bat by produceState(-1 to false) {
        val r = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: android.content.Context, i: android.content.Intent) {
                val lv = i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
                val sc = i.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100)
                val st = i.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1)
                value = (if (lv >= 0 && sc > 0) lv * 100 / sc else -1) to
                    (st == android.os.BatteryManager.BATTERY_STATUS_CHARGING || st == android.os.BatteryManager.BATTERY_STATUS_FULL)
            }
        }
        androidx.core.content.ContextCompat.registerReceiver(
            ctx, r, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        awaitDispose { runCatching { ctx.unregisterReceiver(r) } }
    }
    val (lv, chg) = bat
    if (lv < 0) return
    val low = lv <= 15 && !chg
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            when { chg -> Icons.Rounded.BatteryChargingFull; low -> Icons.Rounded.BatteryAlert; else -> Icons.Rounded.BatteryStd },
            L("Telefon pili", "Phone battery", "Bateria telefonu"), tint = if (low) K.Red else if (chg) K.Green else color, modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(2.dp))
        Text("%$lv", style = T.small.copy(color = if (low) K.Red else color, fontSize = 12.sp))
    }
}

@Composable
private fun MenuDialog(onChangePin: () -> Unit, onSwitchTv: () -> Unit, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val act = ctx as? android.app.Activity
    val kiosk by Kiosk.on.collectAsState()
    var keep by remember { mutableIntStateOf(Idle.keep(ctx)) }
    var customKeep by remember { mutableStateOf(false) }
    var dimOn by remember { mutableStateOf(Idle.dimOn(ctx)) }
    var lockOn by remember { mutableStateOf(Idle.lockOn(ctx)) }
    var lockSec by remember { mutableIntStateOf(Idle.lockSec(ctx)) }
    var st by remember { mutableIntStateOf(Tv.start) }
    var tick by remember { mutableIntStateOf(0) }
    val owner = remember(tick) { Kiosk.owner(ctx) }
    val adminOn = remember(tick) { Idle.adminOn(ctx) }
    val isHome = remember(tick, kiosk) { Kiosk.isHome(ctx) }
    var confirmForget by remember { mutableStateOf(false) }
    var showAdb by remember { mutableStateOf(false) }
    val prefs = remember { ctx.getSharedPreferences("tv", android.content.Context.MODE_PRIVATE) }
    var stepLock by remember { mutableStateOf(prefs.getBoolean("step_lock", false)) }
    var stepPin by remember { mutableStateOf(prefs.getBoolean("step_pin", false)) }
    LaunchedEffect(Unit) { while (true) { delay(1500); tick++ } }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.9f).clip(RoundedCornerShape(28.dp)).background(K.Panel),
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 8.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(L("Ayarlar", "Settings", "Ustawienia"), style = T.title.copy(fontSize = 24.sp), modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, L("Kapat", "Close", "Zamknij"), tint = K.Ink) }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 8.dp)) {

                Section(L("Dokunma kilidi", "Touch lock", "Blokada dotyku"))
                ToggleRow(
                    L("Kullanılmayınca tuşları kilitle", "Lock the buttons when idle", "Blokuj przyciski, gdy nieużywane"),
                    L("Eline alırken yanlışlıkla bir tuşa basılmaz. Açmak için alttaki çubuğu kaydırırsın. Telefonun ses tuşları kilitliyken de çalışır.", "No accidental presses when you pick it up. Slide the bar to unlock. The phone's volume keys still work while locked.", "Brak przypadkowych naciśnięć przy podnoszeniu. Przesuń pasek, aby odblokować. Przyciski głośności działają także po zablokowaniu."),
                    lockOn,
                ) { v -> lockOn = v; Idle.setLockOn(ctx, v) }
                if (lockOn) {
                    Spacer(Modifier.height(8.dp))
                    Chips(listOf(5 to Idle.label(5), 10 to Idle.label(10), 20 to Idle.label(20), 30 to Idle.label(30), 60 to Idle.label(60), 120 to Idle.label(120)), lockSec) {
                        lockSec = it; Idle.setLockSec(ctx, it)
                    }
                }

                Section(L("Ekran açık kalsın", "Keep screen on", "Ekran włączony"))
                Text(L("Dokunulmadan seçtiğin süre boyunca ekran açık kalır, süre dolunca kapanır.", "Keeps the screen on for the chosen time without touching, then turns it off.", "Ekran pozostaje włączony przez wybrany czas bez dotykania, potem się wyłącza."), style = T.small)
                Spacer(Modifier.height(8.dp))
                val presets = listOf(0, 30, 60, 300, 600, 1800, 3600, -1)
                Chips(presets.map { it to Idle.label(it) } + (-2 to if (keep in presets) L("Özel…", "Custom…", "Własny…") else Idle.label(keep)), if (keep in presets) keep else -2) {
                    if (it == -2) customKeep = true else { keep = it; Idle.setKeep(ctx, it) }
                }
                Spacer(Modifier.height(10.dp))
                ToggleRow(
                    L("Süre dolunca ekranı hemen kapat", "Turn the screen off right away", "Wyłącz ekran od razu"),
                    if (adminOn) L("Telefonun kendi kararma ve uyku beklemesi olmadan ekran anında kapanır.", "The screen turns off instantly, without the phone's own dimming and sleep delay.", "Ekran wyłącza się od razu, bez przyciemniania i opóźnienia telefonu.")
                    else L("Bunun için bir kez izin vermen gerekiyor. Not: izin açıkken Kumanda'yı silmeden önce buradan kapatman gerekir.", "This needs a one-time permission. Note: turn it off here before uninstalling Kumanda.", "Wymaga jednorazowego pozwolenia. Uwaga: wyłącz je tutaj przed odinstalowaniem Kumanda."),
                    adminOn,
                ) { v ->
                    if (v) act?.let { Kiosk.openSettings(it, Idle.adminIntent(ctx)) } else { Idle.dropAdmin(ctx); tick++ }
                }
                Spacer(Modifier.height(8.dp))
                ToggleRow(
                    L("Kapanmadan önce karart", "Dim before turning off", "Przyciemnij przed wyłączeniem"),
                    L("Süre bitmeden önce ekran siyaha döner, soluk bir saat kalır. Dokununca kumanda geri gelir.", "Before the time ends the screen goes black with a faint clock. Tap to bring the remote back.", "Przed końcem czasu ekran robi się czarny z bladym zegarem. Dotknij, aby wrócić do pilota."),
                    dimOn,
                ) { v -> dimOn = v; Idle.setDim(ctx, v) }

                Section(L("Dil", "Language", "Język"))
                Chips(listOf(0 to "Türkçe", 1 to "English", 2 to "Polski"), when (Lang.cur) { "en" -> 1; "pl" -> 2; else -> 0 }) {
                    Lang.set(ctx, when (it) { 1 -> "en"; 2 -> "pl"; else -> "tr" })
                }

                Section(L("Açılışta gösterilecek ekran", "Start screen", "Ekran startowy"))
                listOf(L("Dokunmatik", "Touchpad", "Touchpad"), L("Tuşlar · Yön tuşları", "Buttons · Arrows", "Przyciski · Strzałki"), L("Tuşlar · Rakamlar ve kanal", "Buttons · Numbers & channel", "Przyciski · Cyfry i kanał"), L("Uygulamalar", "Apps", "Aplikacje")).forEachIndexed { i, l ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { st = i; Tv.start = i },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = st == i, onClick = { st = i; Tv.start = i }, colors = RadioButtonDefaults.colors(selectedColor = K.Orange))
                        Text(l, style = T.body)
                    }
                }

                Section(L("Kilitli mod", "Locked mode", "Tryb zablokowany"))
                Text(
                    L("Bu telefon sadece kumanda olur: ana ekrana, diğer uygulamalara ve bildirimlere geçilemez. Telefonun geri tuşu televizyonun geri tuşu olur. Çıkmak için buraya şifreyle girip kapatırsın.", "This phone becomes only a remote: no home screen, other apps or notifications. The phone's back button becomes the TV's back button. To exit, come here with your PIN and turn it off.", "Ten telefon staje się tylko pilotem: bez ekranu głównego, innych aplikacji i powiadomień. Przycisk wstecz telefonu działa jak wstecz telewizora. Aby wyjść, wejdź tu z PIN-em i wyłącz."),
                    style = T.small,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(if (kiosk) K.Orange.copy(alpha = 0.12f) else K.Key)
                        .clickable { act?.let { if (kiosk) Kiosk.disable(it) else Kiosk.enable(it) } }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Lock, null, tint = if (kiosk) K.Orange else K.Soft)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (kiosk) L("Kilitli mod açık", "Locked mode on", "Tryb zablokowany włączony") else L("Kilitli modu aç", "Turn on locked mode", "Włącz tryb zablokowany"), style = T.bodyB)
                        Text(if (owner) L("Tam kiosk: çıkış yolu yok", "Full kiosk: no way out", "Pełny kiosk: brak wyjścia") else L("Ekran sabitleme ile", "Using screen pinning", "Przypinanie ekranu"), style = T.small)
                    }
                    Switch(
                        checked = kiosk, onCheckedChange = { v -> act?.let { if (v) Kiosk.enable(it) else Kiosk.disable(it) } },
                        colors = SwitchDefaults.colors(checkedTrackColor = K.Orange),
                    )
                }
                if (kiosk && !owner) {
                    Spacer(Modifier.height(10.dp))
                    Step(isHome, L("Kumanda'yı ana ekran yap", "Make Kumanda the home app", "Ustaw Kumanda jako ekran główny"), L("Ana ekran tuşuna basınca da Kumanda açılır, telefon açılınca da.", "Kumanda opens with the home button and when the phone starts.", "Kumanda otworzy się po naciśnięciu przycisku ekranu głównego i po włączeniu telefonu.")) {
                        act?.let { Kiosk.openSettings(it, android.content.Intent(android.provider.Settings.ACTION_HOME_SETTINGS)) }
                    }
                    Spacer(Modifier.height(8.dp))
                    val km = remember(tick) { ctx.getSystemService(android.app.KeyguardManager::class.java) }
                    val secure = remember(tick) { km.isDeviceSecure }
                    Step(
                        stepLock && !secure, L("Saat ekranı çıkmasın", "No clock screen", "Bez ekranu z zegarem"),
                        L("Telefon ayarlarında Kilit ekranı → Ekran kilidi türü: Yok, ve Always On Display: Kapalı yap. Böylece ekran açılınca saat yerine doğrudan kumanda gelir.", "In phone settings set Lock screen → Screen lock type: None, and Always On Display: Off. The remote then appears directly instead of the clock.", "W ustawieniach telefonu ustaw Ekran blokady → Typ blokady: Brak oraz Always On Display: Wył. Wtedy zamiast zegara od razu pojawi się pilot."),
                        onMark = { stepLock = !stepLock; prefs.edit().putBoolean("step_lock", stepLock).apply() },
                        warn = if (secure) L("Telefonda hâlâ şifre, desen ya da PIN var", "The phone still has a password, pattern or PIN", "Telefon nadal ma hasło, wzór lub PIN") else null,
                    ) {
                        act?.let { Kiosk.openSettings(it, android.content.Intent(android.provider.Settings.ACTION_SETTINGS)) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Step(
                        stepPin, L("Sabitlemeyi şifreye bağla", "Require PIN to unpin", "PIN przy odpinaniu"),
                        L("Telefon ayarlarında “Sabitlemeyi kaldırmadan önce PIN iste” açık olsun. Not: bu, telefonda ekran kilidi olmasını gerektirir; ekran kilidi “Yok” ise ikisinden birini seçmen gerekir. İkisini birden istiyorsan tam kiosk kullan.", "Turn on “Ask for PIN before unpinning” in phone settings. Note: this needs a screen lock; if the screen lock is “None” you must choose one of the two. For both, use full kiosk.", "Włącz „Pytaj o PIN przed odpięciem” w ustawieniach telefonu. Uwaga: wymaga to blokady ekranu; jeśli blokada to „Brak”, musisz wybrać jedno z dwóch. Aby mieć oba, użyj pełnego kiosku."),
                        onMark = { stepPin = !stepPin; prefs.edit().putBoolean("step_pin", stepPin).apply() },
                    ) {
                        act?.let { Kiosk.openSettings(it, android.content.Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS)) }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (owner) L("Tam kiosk etkin. Telefonu normale döndürmek için", "Full kiosk is active. To return the phone to normal", "Pełny kiosk jest aktywny. Aby przywrócić telefon") else L("Tam kiosk nasıl yapılır?", "How to set up full kiosk?", "Jak włączyć pełny kiosk?"),
                    style = T.bodyB.copy(color = K.Soft),
                    modifier = Modifier.clickable { showAdb = !showAdb }.padding(vertical = 6.dp),
                )
                if (showAdb) {
                    if (owner) {
                        Text(L("Aşağıdaki tuş kilitli modu kapatır ve Kumanda'nın cihaz sahipliğini bırakır. Telefon sıfırlanmaz.", "The button below turns off locked mode and removes Kumanda as device owner. The phone is not reset.", "Przycisk poniżej wyłącza tryb zablokowany i usuwa Kumanda jako właściciela urządzenia. Telefon nie zostanie zresetowany."), style = T.small)
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = { act?.let { Kiosk.releaseOwner(it) }; tick++ }) { Text(L("Cihaz sahipliğini bırak", "Remove device owner", "Usuń właściciela urządzenia"), style = T.bodyB.copy(color = K.Red)) }
                    } else {
                        Text(
                            L("1. Telefonda hiçbir hesap olmamalı (Google, Samsung). En kolayı telefonu sıfırlayıp kurulumda hesap eklememek.\n", "1. The phone must have no accounts (Google, Samsung). Easiest is to reset it and skip adding accounts during setup.\n", "1. Telefon nie może mieć żadnych kont (Google, Samsung). Najprościej zresetować go i nie dodawać kont podczas konfiguracji.\n") +
                                L("2. Geliştirici seçeneklerinden USB hata ayıklamayı aç, telefonu bilgisayara bağla.\n", "2. Turn on USB debugging in Developer options and connect the phone to a computer.\n", "2. Włącz debugowanie USB w Opcjach programisty i podłącz telefon do komputera.\n") +
                                L("3. Bilgisayarda şu komutu çalıştır:", "3. Run this command on the computer:", "3. Uruchom na komputerze polecenie:"),
                            style = T.small,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "adb shell dpm set-device-owner com.dvlvnt.kumanda/.Admin",
                            style = T.small.copy(color = K.Ink, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(K.Key).padding(10.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(L("Sonra kilitli modu kapatıp açman yeterli. Kumanda bunu kendisi algılar.", "Then turn locked mode off and on again. Kumanda detects it automatically.", "Potem wyłącz i włącz tryb zablokowany. Kumanda wykryje to automatycznie."), style = T.small)
                    }
                }

                Section(L("Güvenlik", "Security", "Bezpieczeństwo"))
                MenuItem(L("Ayarlar şifresini değiştir", "Change settings PIN", "Zmień PIN ustawień"), onClick = onChangePin)

                Section(L("Televizyon", "TV", "Telewizor"))
                Text("${Tv.name}  ·  ${Tv.ip ?: "-"}", style = T.body)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (Tv.isBeko) L(
                        "Beko / Arçelik / Grundig Smart TV (port ${Tv.port}). Telefonun ses tuşları televizyonun sesini değiştirir.",
                        "Beko / Arçelik / Grundig Smart TV (port ${Tv.port}). The phone's volume keys change the TV volume.",
                        "Beko / Arçelik / Grundig Smart TV (port ${Tv.port}). Przyciski głośności telefonu zmieniają głośność telewizora.",
                    ) else L(
                        "Kapalı televizyonu açabilmek için televizyonda Ayarlar → Genel → Cihazlar → “Mobil ile TV'yi aç” açık olmalı. Telefonun ses tuşları televizyonun sesini değiştirir.",
                        "To turn the TV on from off, enable Settings → General → Devices → “Turn on via Mobile” on the TV. The phone's volume keys change the TV volume.",
                        "Aby włączać wyłączony telewizor, włącz na nim Ustawienia → Ogólne → Urządzenia → „Włącz przez urządzenie mobilne”. Przyciski głośności telefonu zmieniają głośność telewizora.",
                    ),
                    style = T.small,
                )
                Spacer(Modifier.height(8.dp))
                MenuItem(L("Televizyon değiştir / ekle", "Switch or add TV", "Zmień lub dodaj telewizor")) { onClose(); onSwitchTv() }
                Spacer(Modifier.height(6.dp))
                MenuItem(L("Tüm televizyonları unut", "Forget all TVs", "Zapomnij wszystkie telewizory"), danger = true) { confirmForget = true }

                Spacer(Modifier.height(28.dp))
                About(Modifier.fillMaxWidth())
                Spacer(Modifier.height(24.dp))
            }
        }
    }
    if (customKeep) {
        var num by remember { mutableStateOf(if (keep > 0) (if (keep % 60 == 0) keep / 60 else keep).toString() else "") }
        var unit by remember { mutableIntStateOf(if (keep > 0 && keep % 60 != 0) 1 else 60) } // 1 sn, 60 dk, 3600 saat
        val sec = (num.toIntOrNull() ?: 0) * unit
        AlertDialog(
            onDismissRequest = { customKeep = false }, containerColor = K.Panel,
            title = { Text(L("Ne kadar açık kalsın?", "How long should it stay on?", "Jak długo ma być włączony?"), style = T.h) },
            text = {
                Column {
                    OutlinedTextField(
                        num, { v -> num = v.filter { it.isDigit() }.take(4) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = T.title.copy(fontSize = 26.sp), shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = K.Orange, unfocusedBorderColor = K.KeyEdge, focusedContainerColor = K.Key, unfocusedContainerColor = K.Key),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    Chips(listOf(1 to "saniye", 60 to "dakika", 3600 to "saat"), unit) { unit = it }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (sec in 10..86_400) L("Dokunulmazsa ${Idle.label(sec)} açık kalır", "Stays on for ${Idle.label(sec)} without touching", "Pozostaje włączony przez ${Idle.label(sec)} bez dotykania") else L("10 saniye ile 24 saat arası bir süre yaz", "Enter a time between 10 seconds and 24 hours", "Wpisz czas od 10 sekund do 24 godzin"),
                        style = T.small.copy(color = if (sec in 10..86_400) K.Soft else K.Red),
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = sec in 10..86_400, onClick = { keep = sec; Idle.setKeep(ctx, sec); customKeep = false }) {
                    Text(L("Kaydet", "Save", "Zapisz"), style = T.bodyB.copy(color = if (sec in 10..86_400) K.Orange else K.KeyEdge))
                }
            },
            dismissButton = { TextButton(onClick = { customKeep = false }) { Text(L("Vazgeç", "Cancel", "Anuluj"), style = T.bodyB.copy(color = K.Ink)) } },
        )
    }
    if (confirmForget) {
        AlertDialog(
            onDismissRequest = { confirmForget = false }, containerColor = K.Panel,
            title = { Text(L("Bu televizyon unutulsun mu?", "Forget this TV?", "Zapomnieć ten telewizor?"), style = T.h) },
            text = { Text(L("Yeni televizyonu arama ekranı açılır. Bu televizyona yeniden bağlanırsan ekranda bir kez onay istenir.", "The TV search screen opens. If you reconnect to this TV, it will ask for approval once.", "Otworzy się wyszukiwanie telewizora. Przy ponownym połączeniu z tym telewizorem trzeba będzie raz zatwierdzić."), style = T.body) },
            confirmButton = { TextButton(onClick = { confirmForget = false; onClose(); Tv.forget() }) { Text(L("Unut", "Forget", "Zapomnij"), style = T.bodyB.copy(color = K.Red)) } },
            dismissButton = { TextButton(onClick = { confirmForget = false }) { Text(L("Vazgeç", "Cancel", "Anuluj"), style = T.bodyB.copy(color = K.Ink)) } },
        )
    }
}

@Composable
private fun Section(t: String) {
    Spacer(Modifier.height(20.dp))
    Text(t, style = T.h)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun Chips(opts: List<Pair<Int, String>>, sel: Int, onSel: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        opts.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (v, l) ->
                    val on = v == sel
                    Box(
                        Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (on) K.Dark else K.Key).clickable { onSel(v) },
                        contentAlignment = Alignment.Center,
                    ) { Text(l, style = T.bodyB.copy(color = if (on) Color.White else K.Ink, fontSize = 14.sp)) }
                }
            }
        }
    }
}

/**
 * Kurulum adımı. Uygulamanın kendisinin denetleyebildiği adımlar kendiliğinden yeşil olur;
 * denetleyemediklerini sen soldaki daireye dokunarak "yaptım" diye işaretlersin.
 */
@Composable
private fun Step(done: Boolean, title: String, sub: String, onMark: (() -> Unit)? = null, warn: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(K.Key).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).then(if (onMark != null) Modifier.clickable(onClick = onMark) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(26.dp).clip(CircleShape).background(if (done) K.Green else Color.Transparent)
                    .border(2.dp, if (done) K.Green else K.KeyEdge, CircleShape),
                contentAlignment = Alignment.Center,
            ) { if (done) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(17.dp)) }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyB.copy(fontSize = 14.sp))
            Text(sub, style = T.small)
            if (warn != null) Text(warn, style = T.small.copy(color = K.Red))
            else if (onMark != null && !done) Text(L("Yaptıktan sonra soldaki daireye dokun", "When done, tap the circle on the left", "Gdy skończysz, dotknij kółka po lewej"), style = T.small.copy(color = K.Orange))
        }
    }
}

@Composable
private fun LockLayer(headerBottom: Float) {
    val density = LocalDensity.current
    var shake by remember { mutableIntStateOf(0) }
    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            // kilitliyken dokunuşlar hiçbir tuşa ulaşmaz
            // en üstteki katman olduğu için alttaki tuşlara dokunuş gitmez; kaydırma çubuğunu engellememek için tüketmeyiz
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                var dragged = false
                do {
                    val e = awaitPointerEvent(PointerEventPass.Final)
                    if (e.changes.any { it.isConsumed }) dragged = true
                } while (e.changes.any { it.pressed })
                if (!dragged) shake++
            }
        },
    ) {
        Box(
            Modifier.fillMaxSize().padding(top = with(density) { headerBottom.toDp() })
                .background(K.Body.copy(alpha = 0.72f)),
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().safeDrawingPadding().padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                L("Kumanda kilitli · ses tuşları çalışır", "Remote locked · volume keys still work", "Pilot zablokowany · przyciski głośności działają"),
                style = T.small.copy(color = K.Ink),
            )
            Spacer(Modifier.height(10.dp))
            SlideToUnlock(shake) { Idle.unlock() }
        }
    }
}

@Composable
private fun SlideToUnlock(shake: Int, onUnlock: () -> Unit) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val x = remember { Animatable(0f) }
    val nudge = remember { Animatable(0f) }
    LaunchedEffect(shake) {
        if (shake > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            nudge.snapTo(0f); nudge.animateTo(1f, tween(140)); nudge.animateTo(-1f, tween(140)); nudge.animateTo(0f, tween(140))
        }
    }
    val density = LocalDensity.current
    var maxPx by remember { mutableStateOf(0f) }
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(68.dp).graphicsLayer { translationX = nudge.value * 10.dp.toPx() }
            .clip(RoundedCornerShape(34.dp)).background(K.Dark)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (maxPx > 0 && x.value > maxPx * 0.75f) {
                                x.animateTo(maxPx, tween(120)); haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onUnlock(); x.snapTo(0f)
                            } else x.animateTo(0f, spring(dampingRatio = 0.6f))
                        }
                    },
                    onDragCancel = { scope.launch { x.animateTo(0f) } },
                ) { ch, d -> ch.consume(); scope.launch { x.snapTo((x.value + d).coerceIn(0f, maxPx)) } }
            },
    ) {
        val thumb = 60.dp
        maxPx = with(density) { (maxWidth - thumb - 8.dp).toPx() }
        val k = if (maxPx > 0) (x.value / maxPx).coerceIn(0f, 1f) else 0f
        Text(
            L("Açmak için kaydır  →", "Slide to unlock  →", "Przesuń, aby odblokować  →"),
            style = T.bodyB.copy(color = Color.White.copy(alpha = 0.75f * (1f - k))),
            modifier = Modifier.align(Alignment.Center).padding(start = 40.dp),
        )
        Box(
            Modifier.padding(4.dp).offset { IntOffset(x.value.roundToInt(), 0) }.size(thumb).clip(CircleShape).background(K.Orange),
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (k > 0.8f) Icons.Rounded.LockOpen else Icons.Rounded.Lock, L("Kilidi aç", "Unlock", "Odblokuj"), tint = Color.White, modifier = Modifier.size(26.dp))
        }
    }
}

/** Sol üstteki simgeden büyüyerek açılan, içeriği sırayla beliren Hakkında kartı. */
@Composable
private fun AboutPopup(from: Offset, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val ver = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "1.0" }
    val p = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    var cardCenter by remember { mutableStateOf(Offset.Zero) }
    LaunchedEffect(Unit) { p.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 320f)) }
    fun close() {
        if (closing) return
        closing = true
        scope.launch { p.animateTo(0f, tween(220)); onClose() }
    }
    BackHandler { close() }
    val v = p.value
    // içerik sırası: her öğe biraz gecikmeli belirir
    fun step(i: Int) = ((v - 0.45f - i * 0.09f) / 0.35f).coerceIn(0f, 1f)

    Box(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f * v.coerceIn(0f, 1f)))
            .pointerInput(Unit) { detectTapGestures { close() } },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .onGloballyPositioned { cardCenter = it.boundsInRoot().center }
                .graphicsLayer {
                    val k = v.coerceIn(0f, 1.2f)
                    scaleX = 0.12f + 0.88f * k; scaleY = 0.12f + 0.88f * k
                    translationX = (from.x - cardCenter.x) * (1f - k).coerceAtLeast(0f)
                    translationY = (from.y - cardCenter.y) * (1f - k).coerceAtLeast(0f)
                    alpha = (v * 3f).coerceIn(0f, 1f)
                }
                .width(260.dp).clip(RoundedCornerShape(28.dp)).background(K.Panel)
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            @Composable
            fun Item(i: Int, content: @Composable () -> Unit) {
                val k = step(i)
                Box(Modifier.graphicsLayer { alpha = k; translationY = (1f - k) * 14.dp.toPx() }) { content() }
            }
            Item(0) {
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(K.Body).border(1.dp, K.KeyEdge, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) { Image(androidx.compose.ui.res.painterResource(com.dvlvnt.kumanda.R.drawable.ic_fg), null, Modifier.fillMaxSize()) }
            }
            Spacer(Modifier.height(10.dp))
            Item(1) { Text("Kumanda", style = T.bodyB.copy(fontSize = 19.sp)) }
            Spacer(Modifier.height(6.dp))
            Item(2) {
                Text(
                    L("Sürüm $ver", "Version $ver", "Wersja $ver"), style = T.key.copy(color = K.Ink),
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(K.KeyEdge.copy(alpha = 0.5f)).padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Item(3) { Box(Modifier.width(24.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(K.Orange)) }
            Spacer(Modifier.height(8.dp))
            Item(4) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(L("Geliştirici", "Developer", "Twórca"), style = T.small)
                    Text("lvnt", style = T.bodyB.copy(fontSize = 17.sp, letterSpacing = 2.sp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Item(5) {
                Text(
                    L("Tamam", "OK", "OK"), style = T.bodyB.copy(color = K.Orange),
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable { close() }.padding(horizontal = 22.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/** Hakkında: ayarlarda ve ilk kurulum ekranında aynı görünüm. */
@Composable
fun About(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val ver = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "1.0" }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(L("Hakkında", "About", "O aplikacji"), style = T.small)
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)).background(K.Body).border(1.dp, K.KeyEdge, RoundedCornerShape(15.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Image(androidx.compose.ui.res.painterResource(com.dvlvnt.kumanda.R.drawable.ic_fg), null, Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(8.dp))
        Text("Kumanda", style = T.bodyB.copy(fontSize = 17.sp))
        Spacer(Modifier.height(4.dp))
        Text(
            L("Sürüm $ver", "Version $ver", "Wersja $ver"),
            style = T.key.copy(color = K.Ink),
            modifier = Modifier.clip(RoundedCornerShape(50)).background(K.KeyEdge.copy(alpha = 0.5f)).padding(horizontal = 10.dp, vertical = 3.dp),
        )
        Spacer(Modifier.height(8.dp))
        Box(Modifier.width(24.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(K.Orange))
        Spacer(Modifier.height(6.dp))
        Text(L("Geliştirici", "Developer", "Twórca"), style = T.small)
        Text("lvnt", style = T.bodyB.copy(fontSize = 16.sp, letterSpacing = 2.sp))
        Spacer(Modifier.height(12.dp))
        val upd by Updater.state.collectAsState()
        val label = when (val u = upd) {
            UpdateState.Checking -> L("Denetleniyor…", "Checking…", "Sprawdzanie…")
            UpdateState.UpToDate -> L("Güncel ✓", "Up to date ✓", "Aktualna ✓")
            is UpdateState.Available -> L("Yeni sürüm: v${u.info.versionName}", "New version: v${u.info.versionName}", "Nowa wersja: v${u.info.versionName}")
            is UpdateState.Downloading -> L("İndiriliyor…", "Downloading…", "Pobieranie…")
            is UpdateState.Ready -> L("Yüklemeye hazır", "Ready to install", "Gotowe do instalacji")
            is UpdateState.Error -> L("Tekrar dene", "Try again", "Spróbuj ponownie")
            UpdateState.Idle -> L("Güncellemeleri denetle", "Check for updates", "Sprawdź aktualizacje")
        }
        Text(
            label,
            style = T.key.copy(
                color = when (upd) {
                    is UpdateState.Available, is UpdateState.Ready -> Color.White
                    UpdateState.UpToDate -> K.Green
                    is UpdateState.Error -> K.Red
                    else -> K.Orange
                },
                fontSize = 13.sp,
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (upd is UpdateState.Available || upd is UpdateState.Ready) K.Orange else K.Key)
                .clickable {
                    when (val u = upd) {
                        is UpdateState.Available -> Updater.downloadAndInstall(ctx, u.info)
                        is UpdateState.Ready -> Updater.install(ctx, u.file)
                        else -> Updater.check(ctx, manual = true)
                    }
                }
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (upd is UpdateState.Available && (upd as UpdateState.Available).info.notes.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                (upd as UpdateState.Available).info.notes,
                style = T.small.copy(color = K.Ink),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(K.Key).padding(10.dp),
            )
        }
        if (upd is UpdateState.Error) {
            Spacer(Modifier.height(4.dp))
            Text((upd as UpdateState.Error).message, style = T.small.copy(color = K.Red), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ToggleRow(title: String, sub: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(K.Key).clickable { onChange(!on) }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = T.bodyB.copy(fontSize = 14.sp))
            Text(sub, style = T.small)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = on, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = K.Orange))
    }
}

@Composable
private fun MenuItem(t: String, danger: Boolean = false, onClick: () -> Unit) {
    Text(
        t, style = T.bodyB.copy(color = if (danger) K.Red else K.Ink),
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(K.Key).clickable(onClick = onClick).padding(14.dp),
    )
}

/** Bekleme ekranı: siyah zemin, soluk saat; AMOLED ekranda neredeyse pil harcamaz. */
@Composable
fun Standby() {
    val ch by Tv.channel.collectAsState()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(5_000); now = System.currentTimeMillis() } }
    val fmt = remember { java.text.SimpleDateFormat("HH:mm", Lang.locale) }
    // ekran yanmasın diye konum birkaç dakikada bir değişir
    val slot = ((now / 180_000L) % 5).toInt()
    val bias = listOf(-0.4f to -0.5f, 0.3f to -0.2f, -0.2f to 0.2f, 0.4f to 0.45f, 0f to -0.05f)[slot]
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            Modifier.align(androidx.compose.ui.BiasAlignment(bias.first, bias.second)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(fmt.format(java.util.Date(now)), style = T.title.copy(color = Color(0xFF4A4A4A), fontSize = 64.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium))
            ch?.let { Text(L("Kanal ${it.number}  ${it.name}", "Channel ${it.number}  ${it.name}", "Kanał ${it.number}  ${it.name}"), style = T.small.copy(color = Color(0xFF3A3A3A))) }
            Spacer(Modifier.height(4.dp))
            PhoneBattery(Color(0xFF3A3A3A))
        }
    }
}

/**
 * Ayarlara giriş şifresi: 4 rakam. İlk seferde belirlenir (iki kez yazılır), sonra her girişte sorulur.
 */
@Composable
private fun PinDialog(newPin: Boolean, onCancel: () -> Unit, onOk: () -> Unit) {
    var entered by remember { mutableStateOf("") }
    var first by remember { mutableStateOf<String?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var shake by remember { mutableIntStateOf(0) }
    var wait by remember { mutableLongStateOf(Tv.pinWait()) }
    LaunchedEffect(wait) { if (wait > 0) { delay(1000); wait = Tv.pinWait() } }
    val dx by animateFloatAsState(if (shake % 2 == 1) 1f else 0f, spring(dampingRatio = 0.2f, stiffness = 2500f), label = "sh")

    LaunchedEffect(entered) {
        if (entered.length < 4) return@LaunchedEffect
        delay(120)
        if (newPin) {
            val f = first
            if (f == null) { first = entered; entered = ""; err = null }
            else if (f == entered) { Tv.setPin(entered); Tv.say(L("Şifre kaydedildi", "PIN saved", "PIN zapisany")); onOk() }
            else { first = null; entered = ""; err = L("İki şifre aynı değil, baştan yaz", "The PINs don't match, start again", "PIN-y się różnią, zacznij od nowa"); shake++ }
        } else {
            if (Tv.checkPin(entered)) onOk()
            else { entered = ""; wait = Tv.pinWait(); err = if (wait > 0) null else L("Şifre yanlış", "Wrong PIN", "Błędny PIN"); shake++ }
        }
    }

    Dialog(onDismissRequest = onCancel) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(K.Panel).padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(K.Dark), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Lock, null, tint = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                when {
                    !newPin -> L("Ayarlar şifresi", "Settings PIN", "PIN ustawień")
                    first == null -> L("4 haneli şifre belirle", "Set a 4-digit PIN", "Ustaw 4-cyfrowy PIN")
                    else -> L("Şifreyi tekrar yaz", "Enter the PIN again", "Wpisz PIN ponownie")
                },
                style = T.h,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    wait > 0 -> L("Çok fazla yanlış deneme. ${(wait + 999) / 1000} sn bekle.", "Too many wrong tries. Wait ${(wait + 999) / 1000} s.", "Zbyt wiele błędnych prób. Poczekaj ${(wait + 999) / 1000} s.")
                    err != null -> err!!
                    newPin -> L("Ayarlara girerken bu şifre sorulacak", "This PIN will be asked when opening settings", "Ten PIN będzie wymagany przy otwieraniu ustawień")
                    else -> L("Devam etmek için şifreni yaz", "Enter your PIN to continue", "Wpisz PIN, aby kontynuować")
                },
                style = T.small.copy(color = if (err != null || wait > 0) K.Red else K.Soft), textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.graphicsLayer { translationX = dx * 14.dp.toPx() }, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { i ->
                    Box(
                        Modifier.size(16.dp).clip(CircleShape)
                            .background(if (i < entered.length) K.Orange else K.KeyEdge),
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "sil"))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                keys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { k ->
                            val m = Modifier.size(width = 72.dp, height = 56.dp)
                            when (k) {
                                "" -> Spacer(m)
                                "sil" -> IconKey(Icons.Rounded.Backspace, L("Sil", "Delete", "Usuń"), m) { entered = entered.dropLast(1) }
                                else -> KeyCap(m, desc = k, onClick = {
                                    if (wait == 0L && entered.length < 4) { entered += k; err = null }
                                }) { Text(k, style = T.title.copy(fontSize = 24.sp)) }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = onCancel) { Text(L("Vazgeç", "Cancel", "Anuluj"), style = T.bodyB.copy(color = K.Soft)) }
        }
    }
}
