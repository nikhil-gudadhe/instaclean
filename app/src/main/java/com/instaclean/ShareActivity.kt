
package com.instaclean

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

class ShareActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingShare(intent)
    }

    private fun handleIncomingShare(incomingIntent: Intent?) {

        val sharedText = when (incomingIntent?.action) {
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
            showToast("No link received.")
            finish()
            return
        }

        val result = InstagramUrlCleaner.clean(sharedText)

        if (!result.success || result.cleanedUrl == null) {
            showToast(result.message)
            finish()
            return
        }

        val clipboard = getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText(
                "Clean Instagram URL",
                result.cleanedUrl
            )
        )

        showToast("✓ Copied")
        finish()
    }

    private fun showToast(message: String) {
        Toast.makeText(
            applicationContext,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}
