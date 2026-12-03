package com.auto.keyboard
import android.accessibilityservice.AccessibilityService
import android.os.*
import android.view.KeyEvent
import android.view.accessibility.*
import kotlin.random.Random

class TypeService : AccessibilityService() {
    private val h = Handler(Looper.getMainLooper())
    private var running = false
    private var lastUp = 0L
    private var msg = ""; private var i = 0; private var prefix = ""
    private lateinit var words: List<String>

    override fun onServiceConnected() { words = WordList.load(this) }
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() { stop() }
    override fun onDestroy() { stop(); super.onDestroy() }

    // ضغطتين على رفع الصوت = تشغيل/إيقاف
    override fun onKeyEvent(ev: KeyEvent): Boolean {
        if (ev.keyCode != KeyEvent.KEYCODE_VOLUME_UP || ev.action != KeyEvent.ACTION_DOWN || ev.repeatCount > 0) return false
        val now = SystemClock.uptimeMillis()
        if (now - lastUp < 450) { lastUp = 0; if (running) stop() else start(); return true }
        lastUp = now; return false
    }

    private fun start() {
        if (!Prefs.b(this, "enabled", false)) return
        words = WordList.load(this)
        if (words.isEmpty()) return
        running = true; prefix = ""; next(); h.post(tick)
    }
    private fun stop() { running = false; h.removeCallbacksAndMessages(null) }
    private fun next() { msg = WordList.build(words, Prefs.s(this, "style", "تركيب")); i = 0 }

    private fun charDelay(): Long {
        val base = Prefs.i(this, "base", 80); val max = Prefs.i(this, "max", 200)
        return if (Prefs.b(this, "human", true)) Random.nextLong(base.toLong(), maxOf(base, max).toLong() + 1) else base.toLong()
    }
    private fun input(): AccessibilityNodeInfo? = rootInActiveWindow?.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)

    private val tick = object : Runnable { override fun run() {
        if (!running) return
        val n = input() ?: return stop()
        if (i < msg.length) {
            i++
            val b = Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, prefix + msg.substring(0, i)) }
            n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b)
            h.postDelayed(this, charDelay())
        } else {
            if (Prefs.b(this@TypeService, "multi", false)) prefix += msg + "\n"
            else if (Prefs.b(this@TypeService, "autosend", false)) send(n)
            next()
            h.postDelayed(this, Prefs.i(this@TypeService, "gap", 500).toLong())
        }
    } }

    private fun send(n: AccessibilityNodeInfo) {
        if (Build.VERSION.SDK_INT >= 30 &&
            n.performAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.id)) return
        val root = rootInActiveWindow ?: return
        for (t in listOf("إرسال", "Send")) {
            root.findAccessibilityNodeInfosByText(t).firstOrNull { it.isClickable }?.let {
                it.performAction(AccessibilityNodeInfo.ACTION_CLICK); return }
        }
    }
}
