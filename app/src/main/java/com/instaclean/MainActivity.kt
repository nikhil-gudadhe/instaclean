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
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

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

        if (incomingIntent == null) {
            finish()
            return
        }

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

        showCopiedToast()

        finish()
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

    private fun showCopiedToast() {

        val density = resources.displayMetrics.density

        val icon = TextView(this).apply {
            text = "✓"
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(74, 222, 128))
            gravity = Gravity.CENTER
        }

        val message = TextView(this).apply {
            text = "Copied"
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(
                (18 * density).toInt(),
                (10 * density).toInt(),
                (18 * density).toInt(),
                (10 * density).toInt()
            )

            background = GradientDrawable().apply {
                setColor(Color.rgb(38, 38, 38))
                cornerRadius = 50 * density
            }

            addView(
                icon,
                LinearLayout.LayoutParams(
                    (24 * density).toInt(),
                    (24 * density).toInt()
                )
            )

            addView(message)
        }

        Toast(this).apply {
            duration = Toast.LENGTH_SHORT
            view = container
            setGravity(
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
                0,
                (80 * density).toInt()
            )
            show()
        }
    }

    private fun showError(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()

        finish()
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
}
