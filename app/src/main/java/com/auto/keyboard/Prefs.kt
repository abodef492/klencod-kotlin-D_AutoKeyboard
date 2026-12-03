package com.auto.keyboard
import android.content.Context
object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("p", 0)
    fun b(c: Context, k: String, d: Boolean) = sp(c).getBoolean(k, d)
    fun i(c: Context, k: String, d: Int) = sp(c).getInt(k, d)
    fun s(c: Context, k: String, d: String) = sp(c).getString(k, d) ?: d
    fun put(c: Context, k: String, v: Any) = sp(c).edit().apply {
        when (v) { is Boolean -> putBoolean(k, v); is Int -> putInt(k, v); is String -> putString(k, v) } }.apply()
}
