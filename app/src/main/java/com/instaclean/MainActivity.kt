package com.instaclean

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent?.action == Intent.ACTION_MAIN) {
            showWelcomeScreen()
        } else {
            handleIncomingShare(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingShare(intent)
    }

    private fun handleIncomingShare(incomingIntent: Intent?) {

        if (incomingIntent == null) return

        val sharedText = when (incomingIntent.action) {

            Intent.ACTION_SEND ->
                incomingIntent.getCharSequenceExtra(
                    Intent.EXTRA_TEXT
                )?.toString()

            Intent.ACTION_PROCESS_TEXT ->
                incomingIntent.getCharSequenceExtra(
                    Intent.EXTRA_PROCESS_TEXT
                )?.toString()

            else -> null
        }

        if (sharedText.isNullOrBlank()) {
            showError("No Instagram link received.")
            return
        }

        val result = InstagramUrlCleaner.clean(sharedText)

        if (!result.success || result.cleanedUrl == null) {
            showError(result.message)
            return
        }

        copyToClipboard(result.cleanedUrl)

        showCopiedTick()
    }

    private fun copyToClipboard(url: String) {

        val clipboard = getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as ClipboardManager

        val clip = ClipData.newPlainText(
            "Clean Instagram URL",
            url
        )

        clipboard.setPrimaryClip(clip)
    }

    private fun showCopiedTick() {

        val density = resources.displayMetrics.density
        val iconSize = (64 * density).toInt()

        val tick = TextView(this).apply {

            text = "✓"
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)

            gravity = Gravity.CENTER

            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(34, 197, 94))
            }

            layoutParams = FrameLayout.LayoutParams(
                iconSize,
                iconSize,
                Gravity.CENTER
            )
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            addView(tick)
        }

        setContentView(root)

        // Subtle scale-in animation
        tick.scaleX = 0.5f
        tick.scaleY = 0.5f
        tick.alpha = 0f

        tick.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(180)
            .start()

        // Close automatically after confirmation
        handler.postDelayed({
            finish()
        }, 900)
    }

    private fun showError(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()

        handler.postDelayed({
            finish()
        }, 1500)
    }

    private fun showWelcomeScreen() {

        val welcome = TextView(this).apply {

            text = """
                InstaClean

                Share Instagram links privately.

                How to use:

                1. Open Instagram.
                2. Tap Share on a Reel or post.
                3. Select InstaClean.
                4. Your cleaned link is copied automatically.

                Just one tap!
            """.trimIndent()

            textSize = 18f
            setTextColor(Color.BLACK)
            setPadding(40, 60, 40, 40)
        }

        setContentView(welcome)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
