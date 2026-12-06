package com.dvlvnt.kumanda

import android.app.Activity
import android.app.ActivityManager
import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.UserManager
import kotlinx.coroutines.flow.MutableStateFlow

/** Cihaz sahibi olunca (adb ile) tam kiosk için gereken alıcı. */
class Admin : DeviceAdminReceiver()

private fun prefs(c: Context): SharedPreferences = c.getSharedPreferences("tv", Context.MODE_PRIVATE)

/**
 * Kilitli mod: uygulama ekrana sabitlenir, ana ekran olur; çıkış yalnızca şifreyle.
 * Telefon "cihaz sahibi" yapıldıysa Android'in kendi kaçış yolları da kapanır.
 */
object Kiosk {
    private const val HOME = "com.dvlvnt.kumanda.HomeAlias"
    val on = MutableStateFlow(false)
    private var lastAsk = 0L

    fun init(c: Context) { on.value = prefs(c).getBoolean("kiosk", false) }

    fun owner(c: Context): Boolean =
        c.getSystemService(DevicePolicyManager::class.java).isDeviceOwnerApp(c.packageName)

    private fun admin(c: Context) = ComponentName(c, Admin::class.java)

    fun pinned(c: Context): Boolean =
        c.getSystemService(ActivityManager::class.java).lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE

    /** Kumanda telefonun varsayılan ana ekranı mı? */
    fun isHome(c: Context): Boolean {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val r = c.packageManager.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
        return r?.activityInfo?.packageName == c.packageName
    }

    fun enable(a: Activity) {
        prefs(a).edit().putBoolean("kiosk", true).apply()
        on.value = true
        a.packageManager.setComponentEnabledSetting(ComponentName(a, HOME), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        if (owner(a)) ownerSetup(a, true)
        lastAsk = 0
        if (!owner(a) && !isHome(a)) openSettings(a, Intent(android.provider.Settings.ACTION_HOME_SETTINGS))
        else enter(a)
    }

    fun disable(a: Activity) {
        prefs(a).edit().putBoolean("kiosk", false).apply()
        on.value = false
        if (owner(a)) ownerSetup(a, false)
        runCatching { a.stopLockTask() }
        a.packageManager.setComponentEnabledSetting(ComponentName(a, HOME), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
    }

    /** Telefon ayarlarına geçmek için sabitlemeyi geçici kaldırır; geri dönünce yeniden sabitlenir. */
    fun openSettings(a: Activity, i: Intent) {
        if (pinned(a) && !owner(a)) runCatching { a.stopLockTask() }
        lastAsk = 0
        runCatching { a.startActivity(i) }
    }

    /** Ekrana sabitler; kullanıcı Android'in sorusuna hayır derse sürekli sormaz. */
    fun enter(a: Activity) {
        if (!on.value || pinned(a)) return
        if (System.currentTimeMillis() - lastAsk < 15_000) return
        lastAsk = System.currentTimeMillis()
        runCatching { a.startLockTask() }
    }

    private fun ownerSetup(c: Context, enable: Boolean) = runCatching {
        val dpm = c.getSystemService(DevicePolicyManager::class.java)
        val ad = admin(c)
        dpm.setLockTaskPackages(ad, if (enable) arrayOf(c.packageName) else emptyArray())
        if (Build.VERSION.SDK_INT >= 28) dpm.setLockTaskFeatures(ad, DevicePolicyManager.LOCK_TASK_FEATURE_NONE)
        dpm.setKeyguardDisabled(ad, enable)
        dpm.setStatusBarDisabled(ad, enable)
        if (enable) {
            val f = IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME); addCategory(Intent.CATEGORY_DEFAULT) }
            dpm.addPersistentPreferredActivity(ad, f, ComponentName(c.packageName, HOME))
            dpm.addUserRestriction(ad, UserManager.DISALLOW_SAFE_BOOT)
        } else {
            dpm.clearPackagePersistentPreferredActivities(ad, c.packageName)
            dpm.clearUserRestriction(ad, UserManager.DISALLOW_SAFE_BOOT)
        }
    }

    /** Cihaz sahipliğini bırakır (telefon normale döner, sıfırlama gerekmez). */
    fun releaseOwner(a: Activity) = runCatching {
        if (on.value) disable(a)
        a.getSystemService(DevicePolicyManager::class.java).clearDeviceOwnerApp(a.packageName)
    }
}

/**
 * Ekran ayarı: dokunulmayınca önce karartılmış bekleme ekranı, süre dolunca normal kapanma.
 * keep: 0 kapalı (telefonun kendi ayarı), -1 sürekli, diğerleri saniye.
 */
object Idle {
    val last = MutableStateFlow(System.currentTimeMillis())
    val dim = MutableStateFlow(false)
    const val DIM_AFTER = 45_000L

    fun touch() { last.value = System.currentTimeMillis(); if (dim.value) dim.value = false }

    /** Saniye: 0 kapalı, -1 sürekli. */
    fun keep(c: Context): Int {
        val p = prefs(c)
        // varsayılan 30 sn
        return p.getInt("keepS2", 30)
    }
    fun setKeep(c: Context, sec: Int) { prefs(c).edit().putInt("keepS2", sec).apply(); touch() }

    // ---- dokunma kilidi ----
    val locked = MutableStateFlow(false)
    fun lockOn(c: Context) = prefs(c).getBoolean("tlock", true)
    fun setLockOn(c: Context, v: Boolean) { prefs(c).edit().putBoolean("tlock", v).apply(); if (!v) locked.value = false; touch() }
    fun lockSec(c: Context) = prefs(c).getInt("tlockS", 10)
    fun setLockSec(c: Context, v: Int) { prefs(c).edit().putInt("tlockS", v).apply(); touch() }
    fun unlock() { locked.value = false; touch() }

    /** Kararma (bekleme ekranı) açık mı; varsayılan kapalı. */
    fun dimOn(c: Context) = prefs(c).getBoolean("dim", false)
    fun setDim(c: Context, v: Boolean) { prefs(c).edit().putBoolean("dim", v).apply(); touch() }

    /** Ekranı anında kapatmak için cihaz yöneticisi izni (kilitli mod ve tam kiosktan bağımsız). */
    fun adminOn(c: Context): Boolean =
        c.getSystemService(DevicePolicyManager::class.java).isAdminActive(ComponentName(c, Admin::class.java))

    fun adminIntent(c: Context): Intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, ComponentName(c, Admin::class.java))
        .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, L("Süre dolunca ekranı hemen kapatabilmek için.", "To turn the screen off right away when the time is up.", "Aby od razu wyłączać ekran po upływie czasu."))

    fun dropAdmin(c: Context) = runCatching {
        if (!Kiosk.owner(c)) c.getSystemService(DevicePolicyManager::class.java).removeActiveAdmin(ComponentName(c, Admin::class.java))
    }

    /** Ekranı kapatır; izin yoksa false döner. */
    fun screenOff(c: Context): Boolean = runCatching {
        if (!adminOn(c)) return false
        c.getSystemService(DevicePolicyManager::class.java).lockNow()
        true
    }.getOrDefault(false)

    /** Kısa sürelerde kararma, sürenin yarısında başlar. */
    fun dimAfter(sec: Int): Long = if (sec < 0) DIM_AFTER else minOf(DIM_AFTER, sec * 500L)

    fun label(sec: Int): String = when {
        sec == 0 -> L("Kapalı", "Off", "Wył.")
        sec < 0 -> L("Sürekli", "Always", "Zawsze")
        sec < 60 -> L("$sec sn", "$sec s", "$sec s")
        sec % 3600 == 0 -> L("${sec / 3600} saat", "${sec / 3600} h", "${sec / 3600} godz.")
        sec >= 3600 -> L("${sec / 3600} sa ${(sec % 3600) / 60} dk", "${sec / 3600} h ${(sec % 3600) / 60} min", "${sec / 3600} godz. ${(sec % 3600) / 60} min")
        sec % 60 == 0 -> L("${sec / 60} dk", "${sec / 60} min", "${sec / 60} min")
        else -> L("${sec / 60} dk ${sec % 60} sn", "${sec / 60} min ${sec % 60} s", "${sec / 60} min ${sec % 60} s")
    }
}
