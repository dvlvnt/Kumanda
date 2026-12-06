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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Tv.init(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(K.Body.toArgb(), K.Body.toArgb()),
            navigationBarStyle = SystemBarStyle.light(K.Body.toArgb(), K.Body.toArgb()),
        )
        setContent {
            KTheme {
                val st by Tv.state.collectAsState()
                // bir kez eşleşmişse hep kumanda ekranı; değilse arama ekranı
                val remote = st == St.READY || (Tv.paired && st != St.PROMPT)
                AnimatedContent(remote, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "m") { r ->
                    if (r) Remote() else Connect()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Tv.ensure()
    }

    /** Telefonun ses tuşları televizyonun sesini açıp kısar. */
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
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
        val text = intent?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        val url = Regex("https?://\\S+").find(text)?.value ?: text.trim()
        if (url.isBlank() || Tv.ip == null) {
            Toast.makeText(this, if (Tv.ip == null) "Önce Kumanda'da televizyonu bağla" else "Link bulunamadı", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        val app = applicationContext
        val owner = this
        Toast.makeText(app, "Televizyonda açılıyor…", Toast.LENGTH_SHORT).show()
        kotlinx.coroutines.MainScope().launch {
            if (Tv.state.value != St.READY) Tv.connect()
            var waited = 0
            while (Tv.state.value != St.READY && waited < 8000) { delay(200); waited += 200 }
            if (Tv.state.value == St.READY) Tv.openLink(url)
            else Toast.makeText(app, "Televizyona ulaşılamadı", Toast.LENGTH_SHORT).show()
            owner.finish()
        }
    }
}

