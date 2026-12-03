package com.auto.keyboard
import android.app.Activity
import android.content.Intent
import android.os.*
import android.view.WindowManager
import android.widget.ImageView
class SplashActivity : Activity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)
        setContentView(ImageView(this).apply { setImageResource(R.drawable.dragon); scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0f; animate().alpha(1f).setDuration(800).start() })
        Handler(Looper.getMainLooper()).postDelayed({ startActivity(Intent(this, MainActivity::class.java)); finish() }, 2200)
    }
}
