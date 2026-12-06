package com.dvlvnt.kumanda

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/** Uygulama dili: Türkçe, İngilizce, Lehçe. Ayarlardan değişir, ekranlar anında güncellenir. */
object Lang {
    var cur by mutableStateOf("tr")
        private set

    fun init(c: Context) {
        val p = c.getSharedPreferences("tv", Context.MODE_PRIVATE)
        cur = p.getString("lang", null) ?: when (Locale.getDefault().language) {
            "en" -> "en"; "pl" -> "pl"; else -> "tr"
        }
    }

    fun set(c: Context, l: String) {
        cur = l
        c.getSharedPreferences("tv", Context.MODE_PRIVATE).edit().putString("lang", l).apply()
    }

    val locale: Locale get() = when (cur) { "en" -> Locale.ENGLISH; "pl" -> Locale("pl"); else -> Locale("tr") }
}

/** Metni seçili dilde verir. */
fun L(tr: String, en: String, pl: String): String = when (Lang.cur) {
    "en" -> en
    "pl" -> pl
    else -> tr
}
