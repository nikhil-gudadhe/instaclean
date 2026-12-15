package com.instaclean

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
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

        // Close immediately. Android handles clipboard feedback.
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
            setTextColor(android.graphics.Color.BLACK)
            setPadding(40, 60, 40, 40)
        }

        setContentView(welcome)
    }
}