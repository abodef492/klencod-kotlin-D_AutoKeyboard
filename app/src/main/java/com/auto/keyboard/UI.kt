package com.auto.keyboard
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
class Theme(val dark: Boolean) {
    val bg = if (dark) 0xFF0B0F19.toInt() else 0xFFF1F4FB.toInt()
    val card = if (dark) 0xFF161B22.toInt() else Color.WHITE
    val text = if (dark) Color.WHITE else 0xFF1F2937.toInt()
    val sub = if (dark) 0xFF9CA3AF.toInt() else 0xFF6B7280.toInt()
    val accent = 0xFF6366F1.toInt()
}
object UI {
    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()
    fun rounded(c: Context, color: Int, r: Int = 20) = GradientDrawable().apply { setColor(color); cornerRadius = dp(c, r).toFloat() }
    fun card(c: Context, t: Theme) = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL; background = rounded(c, t.card); setPadding(dp(c,20),dp(c,16),dp(c,20),dp(c,16))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(c,16),dp(c,8),dp(c,16),dp(c,8)) } }
    fun text(c: Context, s: String, t: Theme, size: Float = 16f, color: Int = t.text) = TextView(c).apply {
        text = s; textSize = size; setTextColor(color); setPadding(0, dp(c,6), 0, dp(c,6)); textAlignment = View.TEXT_ALIGNMENT_VIEW_START }
    fun button(c: Context, s: String, t: Theme, primary: Boolean = false, onClick: () -> Unit) = Button(c).apply {
        text = s; setTextColor(if (primary) Color.WHITE else t.accent)
        background = rounded(c, if (primary) t.accent else if (t.dark) 0xFF21262D.toInt() else 0xFFEEF0FA.toInt(), 16)
        setOnClickListener { onClick() } }
    fun page(c: Context, t: Theme, vararg v: View): View = ScrollView(c).apply {
        setBackgroundColor(t.bg); layoutDirection = View.LAYOUT_DIRECTION_RTL
        addView(LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(c,40), 0, dp(c,24)); v.forEach { addView(it) } }) }
}
