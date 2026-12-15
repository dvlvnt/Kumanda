package com.dvlvnt.kumanda

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import com.dvlvnt.kumanda.net.St
import com.dvlvnt.kumanda.net.Tv
import com.dvlvnt.kumanda.ui.Connect
import com.dvlvnt.kumanda.ui.K
import com.dvlvnt.kumanda.ui.KTheme
import com.dvlvnt.kumanda.ui.Remote
import com.dvlvnt.kumanda.ui.Standby
import com.dvlvnt.kumanda.ui.UpdatePrompt
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Tv.init(this)
        Lang.init(this)
        Updater.check(this, manual = false)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(K.Body.toArgb(), K.Body.toArgb()),
            navigationBarStyle = SystemBarStyle.light(K.Body.toArgb(), K.Body.toArgb()),
        )
        Kiosk.init(this)
        // kilitli modda telefonun geri tuşu televizyonun geri tuşu olur
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (Kiosk.on.value) { Tv.button("BACK"); return }
                isEnabled = false; onBackPressedDispatcher.onBackPressed(); isEnabled = true
            }
        })
        setContent {
            KTheme {
                val st by Tv.state.collectAsState()
                val adding by Tv.addingNew.collectAsState()
                val dim by Idle.dim.collectAsState()
                // bir kez eşleşmişse hep kumanda ekranı; yeni TV ekleniyorsa arama ekranı
                val remote = !adding && (st == St.READY || (Tv.paired && st != St.PROMPT))
                Box(Modifier.fillMaxSize()) {
                    AnimatedContent(remote, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "m") { r ->
                        if (r) Remote() else Connect()
                    }
                    AnimatedVisibility(dim, enter = fadeIn(tween(900)), exit = fadeOut(tween(150))) { Standby() }
                    UpdatePrompt()
                }
            }
        }
        // ekranı açık tutma ve karartma
        lifecycleScope.launch {
            var wasAwake = true
            while (true) {
                delay(500)
                // klavye açıkken yazı yazılıyor demektir: dokunmalar klavyeye gittiği için burada sayılmaz,
                // o yüzden klavye açık olduğu sürece kilit/karartma/ekran kapatma beklesin
                val ime = androidx.core.view.ViewCompat.getRootWindowInsets(window.decorView)
                    ?.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime()) == true
                if (ime) Idle.touch()
                val keep = Idle.keep(this@MainActivity)
                val idle = System.currentTimeMillis() - Idle.last.value
                val awake = keep != 0 && (keep < 0 || idle < keep * 1000L)
                val dim = awake && Idle.dimOn(this@MainActivity) && idle > Idle.dimAfter(keep)
                // süre doldu: izin varsa ekranı beklemeden kapat
                if (wasAwake && !awake && keep > 0 && isResumedNow()) Idle.screenOff(this@MainActivity)
                wasAwake = awake
                // dokunma kilidi
                if (Idle.lockOn(this@MainActivity) && !Idle.locked.value && idle > Idle.lockSec(this@MainActivity) * 1000L) Idle.locked.value = true
                if (awake) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val want = if (dim) 0.01f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                if (window.attributes.screenBrightness != want) {
                    window.attributes = window.attributes.also { it.screenBrightness = want }
                }
                if (Idle.dim.value != dim) Idle.dim.value = dim
            }
        }
    }

    private fun isResumedNow() = lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev?.actionMasked == MotionEvent.ACTION_DOWN) {
            val wasDim = Idle.dim.value
            Idle.touch()
            if (wasDim) {
                window.attributes = window.attributes.also { it.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
                return true // bekleme ekranından uyandıran dokunuş bir tuşa basmasın
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onStart() {
        super.onStart()
        Tv.visible = true
        Tv.wakeCheck()
        Idle.touch()
    }

    override fun onStop() {
        Tv.visible = false
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        Kiosk.enter(this)
        // kilitli modda ekran açılınca kilit ekranı yerine doğrudan kumanda gelsin (şifresiz kilitte)
        if (Kiosk.on.value) runCatching {
            getSystemService(android.app.KeyguardManager::class.java).requestDismissKeyguard(this, null)
        }
    }

    /** Telefonun ses tuşları televizyonun sesini açıp kısar. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        Idle.touch()
        if (Tv.state.value == St.READY) when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> { Tv.volUp(); return true }
            KeyEvent.KEYCODE_VOLUME_DOWN -> { Tv.volDown(); return true }
        }
        return super.onKeyDown(keyCode, event)
    }
}

/** Paylaş menüsünden gelen linki televizyonda açar, ekran göstermeden kapanır. */
class ShareActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Tv.init(this)
        Lang.init(this)
        Updater.check(this, manual = false)
        val text = intent?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val url = Regex("https?://\\S+").find(text)?.value ?: text.trim()
        if (url.isBlank() || Tv.ip == null) {
            Toast.makeText(this, if (Tv.ip == null) L("Önce Kumanda'da televizyonu bağla", "Connect the TV in Kumanda first", "Najpierw połącz telewizor w Kumanda") else L("Link bulunamadı", "No link found", "Nie znaleziono linku"), Toast.LENGTH_SHORT).show()
            finish(); return
        }
        val app = applicationContext
        val owner = this
        Toast.makeText(app, L("Televizyonda açılıyor…", "Opening on the TV…", "Otwieranie na telewizorze…"), Toast.LENGTH_SHORT).show()
        kotlinx.coroutines.MainScope().launch {
            if (Tv.state.value != St.READY) Tv.connect()
            var waited = 0
            while (Tv.state.value != St.READY && waited < 8000) { delay(200); waited += 200 }
            if (Tv.state.value == St.READY) Tv.openLink(url)
            else Toast.makeText(app, L("Televizyona ulaşılamadı", "Can't reach the TV", "Brak połączenia z telewizorem"), Toast.LENGTH_SHORT).show()
            owner.finish()
        }
    }
}

