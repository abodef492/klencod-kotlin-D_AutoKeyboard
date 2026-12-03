package com.auto.keyboard
import android.content.Context
import java.io.File
import kotlin.random.Random
object WordList {
    fun load(c: Context): List<String> {
        val f = File(c.filesDir, "words.txt")
        val raw = if (f.exists()) f.readText() else c.assets.open("words.txt").bufferedReader().readText()
        return raw.lines().map { it.trim().take(500) }.filter { it.isNotEmpty() }.distinct()
    }
    // أشكال السب: تركيب / طويلة / قصيرة / ذكي / عادية
    fun build(words: List<String>, style: String): String {
        if (words.isEmpty()) return ""
        fun pick() = words.random()
        return when (style) {
            "تركيب" -> (1..Random.nextInt(2, 4)).joinToString(" ") { pick() }
            "طويلة" -> (1..Random.nextInt(4, 7)).joinToString(" ") { pick() }
            "قصيرة" -> words.filter { it.split(" ").size <= 3 }.ifEmpty { words }.random()
            "ذكي" -> (1..Random.nextInt(1, 5)).joinToString(" ") { pick() }
            else -> pick()
        }
    }
}
