package com.auto.keyboard
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import java.io.File
class SettingsActivity : Activity() {
    private lateinit var t: Theme
    private lateinit var preview: TextView
    override fun onCreate(s: Bundle?) { super.onCreate(s); build() }

    private fun sw(label: String, key: String, def: Boolean, after: (() -> Unit)? = null) = Switch(this).apply {
        text = label; textSize = 16f; setTextColor(t.text); isChecked = Prefs.b(this@SettingsActivity, key, def)
        setPadding(0, UI.dp(this@SettingsActivity, 8), 0, UI.dp(this@SettingsActivity, 8))
        setOnCheckedChangeListener { _, v -> Prefs.put(this@SettingsActivity, key, v); after?.invoke() } }

    private fun slider(label: String, key: String, def: Int, min: Int, max: Int): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        val v = Prefs.i(this@SettingsActivity, key, def)
        val tv = UI.text(this@SettingsActivity, "$label (ms): $v", t, 14f, t.sub)
        addView(tv)
        addView(SeekBar(this@SettingsActivity).apply { this.max = max - min; progress = v - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(b: SeekBar?, p: Int, u: Boolean) { Prefs.put(this@SettingsActivity, key, p + min); tv.text = "$label (ms): ${p + min}" }
                override fun onStartTrackingTouch(b: SeekBar?) {}
                override fun onStopTrackingTouch(b: SeekBar?) {} }) })
    }

    private fun refreshPreview() { preview.text = WordList.build(WordList.load(this), Prefs.s(this, "style", "تركيب")) }

    private fun build() {
        t = Theme(Prefs.b(this, "dark", true))
        val title = UI.text(this, "الإعدادات", t, 24f).apply { textAlignment = View.TEXT_ALIGNMENT_CENTER }
        val c1 = UI.card(this, t).apply {
            addView(sw("تفعيل الكتابة", "enabled", false)); addView(sw("إرسال تلقائي", "autosend", false))
            addView(sw("عدة أسطر", "multi", false)); addView(sw("الوضع الداكن", "dark", true) { build() }) }
        val c2 = UI.card(this, t).apply {
            addView(sw("سرعة بشرية", "human", true))
            addView(slider("السرعة الأساسية", "base", 80, 10, 500))
            addView(slider("أقصى سرعة", "max", 200, 20, 1000))
            addView(slider("فاصل الجمل", "gap", 500, 100, 5000)) }
        preview = UI.text(this, "", t, 17f).apply { setPadding(UI.dp(this@SettingsActivity,12), UI.dp(this@SettingsActivity,16), UI.dp(this@SettingsActivity,12), UI.dp(this@SettingsActivity,16)); gravity = android.view.Gravity.CENTER }
        val c3 = UI.card(this, t).apply {
            addView(UI.text(this@SettingsActivity, "شكل السب", t, 18f))
            val row = LinearLayout(this@SettingsActivity)
            val cur = Prefs.s(this@SettingsActivity, "style", "تركيب")
            listOf("تركيب", "طويلة", "قصيرة", "ذكي", "عادية").forEach { st ->
                row.addView(UI.button(this@SettingsActivity, st, t, st == cur) { Prefs.put(this@SettingsActivity, "style", st); build() }
                    .apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f); textSize = 11f }) }
            addView(HorizontalScrollView(this@SettingsActivity).apply { addView(row) }.also { row.layoutParams = FrameLayout.LayoutParams(UI.dp(this@SettingsActivity, 520), -2) })
        }
        val c4 = UI.card(this, t).apply { addView(UI.text(this@SettingsActivity, "معاينة", t, 13f, t.sub)); addView(preview) }
        val lists = UI.button(this, "القوائم (استيراد ملف txt)", t, true) {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "text/plain"; addCategory(Intent.CATEGORY_OPENABLE) }, 7) }
        lists.layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(UI.dp(this@SettingsActivity,16), UI.dp(this@SettingsActivity,8), UI.dp(this@SettingsActivity,16), 0) }
        setContentView(UI.page(this, t, title, c1, c2, c3, c4, lists)); refreshPreview()
    }

    override fun onActivityResult(rc: Int, res: Int, d: Intent?) {
        super.onActivityResult(rc, res, d)
        val u: Uri = d?.data ?: return
        if (rc != 7 || res != RESULT_OK) return
        try { // حد أقصى 1MB لتجنب ملفات ضخمة
            val txt = contentResolver.openInputStream(u)?.use { it.readBytes().take(1_000_000).toByteArray().toString(Charsets.UTF_8) } ?: return
            File(filesDir, "words.txt").writeText(txt); refreshPreview()
            Toast.makeText(this, "تم: ${WordList.load(this).size} سطر", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) { Toast.makeText(this, "فشل الاستيراد", Toast.LENGTH_SHORT).show() }
    }
}
