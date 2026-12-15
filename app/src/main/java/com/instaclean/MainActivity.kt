
package com.instaclean

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleIncomingShare(intent)

        // Normal app launch: show a simple welcome screen.
        if (intent?.action == Intent.ACTION_MAIN) {
            showWelcomeScreen()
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
                incomingIntent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()

            Intent.ACTION_PROCESS_TEXT ->
                incomingIntent.getCharSequenceExtra(
                    Intent.EXTRA_PROCESS_TEXT
                )?.toString()

            else -> null
        }

        if (sharedText.isNullOrBlank()) return

        val result = InstagramUrlCleaner.clean(sharedText)

        if (!result.success || result.cleanedUrl == null) {
            Toast.makeText(
                this,
                result.message,
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        openAndroidShareSheet(result.cleanedUrl)
    }

    private fun openAndroidShareSheet(cleanedUrl: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, cleanedUrl)
        }

        val chooser = Intent.createChooser(
            shareIntent,
            "Share cleaned Instagram link"
        )

        // Prevent InstaClean from appearing as a target
        // inside its own sharing panel.
        chooser.putExtra(
            Intent.EXTRA_EXCLUDE_COMPONENTS,
            arrayOf(ComponentName(this, MainActivity::class.java))
        )

        try {
            startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open sharing options.",
                Toast.LENGTH_LONG
            ).show()
        }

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
                4. Choose WhatsApp or another app.

                InstaClean will clean the link automatically.
            """.trimIndent()

            textSize = 18f
            setPadding(40, 60, 40, 40)
        }

        setContentView(welcome)
    }
}
