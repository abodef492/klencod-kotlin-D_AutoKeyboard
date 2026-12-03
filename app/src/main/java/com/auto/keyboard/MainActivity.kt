package com.auto.keyboard
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
class MainActivity : Activity() {
    private lateinit var t: Theme
    override fun onResume() { super.onResume(); build() }
    private fun accessOn(): Boolean {
        val v = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return v.contains("$packageName/.TypeService") || v.contains("$packageName/$packageName.TypeService")
    }
    private fun shizukuOn() = try { packageManager.getPackageInfo("moe.shizuku.privileged.api", 0); true } catch (e: Exception) { false }
    private fun row(label: String, ok: Boolean, act: () -> Unit) = LinearLayout(this).apply {
        gravity = android.view.Gravity.CENTER_VERTICAL
        addView(UI.text(this@MainActivity, (if (ok) "🟢 " else "🔴 ") + label, t).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
        if (!ok) addView(UI.button(this@MainActivity, "تفعيل", t) { act() })
    }
    private fun build() {
        t = Theme(Prefs.b(this, "dark", true))
        val header = UI.text(this, "اوتو كل كيبوردات", t, 26f).apply { gravity = android.view.Gravity.CENTER; textAlignment = android.view.View.TEXT_ALIGNMENT_CENTER }
        val ok = accessOn()
        val c1 = UI.card(this, t).apply {
            addView(UI.text(this@MainActivity, if (ok) "جاهز ✅" else "يحتاج إعداد", t, 18f, if (ok) 0xFF22C55E.toInt() else 0xFFEF4444.toInt()))
            addView(row("Shizuku", shizukuOn()) { startActivity(packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api") ?: Intent(Settings.ACTION_SETTINGS)) })
            addView(row("خدمة الوصول", ok) { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        }
        val c2 = UI.card(this, t).apply {
            addView(UI.text(this@MainActivity, "القائمة: ${WordList.load(this@MainActivity).size}", t, 14f, t.sub))
            addView(UI.button(this@MainActivity, "الإعدادات", t, true) { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) })
        }
        val c3 = UI.card(this, t).apply {
            addView(UI.text(this@MainActivity, "كيفية الاستخدام", t, 18f))
            listOf("1. فعّل Shizuku وخدمة الوصول", "2. افتح أي محادثة", "3. اضغط رفع الصوت مرتين", "4. اضغط مرتين مرة أخرى للإيقاف")
                .forEach { addView(UI.text(this@MainActivity, it, t, 15f, t.sub)) }
        }
        setContentView(UI.page(this, t, header, c1, c2, c3))
    }
}