package com.flashcompany.flashlogin.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.flashcompany.flashlogin.R
import com.flashcompany.flashlogin.data.SessionManager

class SplashActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val content = findViewById<View>(R.id.splashContent)
        val logo = findViewById<View>(R.id.splashLogo)

        content.alpha = 0f
        content.translationY = 28f
        content.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(520)
            .setInterpolator(DecelerateInterpolator())
            .start()

        logo.animate()
            .scaleX(1.07f)
            .scaleY(1.07f)
            .setDuration(620)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                logo.animate().scaleX(1f).scaleY(1f).setDuration(240).start()
            }
            .start()

        handler.postDelayed({ route() }, SPLASH_DELAY_MS)
    }

    private fun route() {
        val session = SessionManager(this)
        val destination = if (session.currentUser() != null) HomeActivity::class.java else LoginActivity::class.java
        startActivity(Intent(this, destination))
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    companion object {
        private const val SPLASH_DELAY_MS = 1050L
    }
}
