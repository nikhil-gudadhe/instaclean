package com.instaclean

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var input: EditText
    private lateinit var resultText: TextView
    private lateinit var statusText: TextView
    private lateinit var copyButton: Button
    private lateinit var whatsappButton: Button
    private lateinit var otherShareButton: Button
    private var cleanedUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
        }

        val title = TextView(this).apply {
            text = "InstaClean"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF172033.toInt())
        }
        content.addView(title)

        val subtitle = TextView(this).apply {
            text = "Share Instagram links with fewer attribution parameters."
            textSize = 15f
            setTextColor(0xFF5F6878.toInt())
            setPadding(0, dp(8), 0, dp(22))
        }
        content.addView(subtitle)

        val inputLabel = label("Instagram link")
        content.addView(inputLabel)

        input = EditText(this).apply {
            hint = "Share a Reel or post to InstaClean"
            minLines = 3
            gravity = Gravity.TOP
            setTextSize(15f)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(0xFFF1F3F7.toInt())
        }
        content.addView(input, matchWidth())

        val cleanButton = Button(this).apply {
            text = "Clean link"
            setOnClickListener { cleanCurrentInput() }
        }
        content.addView(cleanButton, buttonLayout())

        content.addView(label("Cleaned link"))
        resultText = TextView(this).apply {
            text = "Your cleaned link will appear here."
            textSize = 15f
            setTextColor(0xFF172033.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(0xFFF1F3F7.toInt())
        }
        content.addView(resultText, matchWidth())

        statusText = TextView(this).apply {
            text = "Links are processed on this device. Nothing is uploaded."
            textSize = 13f
            setTextColor(0xFF47745B.toInt())
            setPadding(0, dp(12), 0, dp(8))
        }
        content.addView(statusText)

        copyButton = Button(this).apply {
            text = "Copy cleaned link"
            isEnabled = false
            setOnClickListener { copyCleanedLink() }
        }
        content.addView(copyButton, buttonLayout())

        whatsappButton = Button(this).apply {
            text = "Share on WhatsApp"
            isEnabled = false
            setOnClickListener { shareToWhatsApp() }
        }
        content.addView(whatsappButton, buttonLayout())

        otherShareButton = Button(this).apply {
            text = "Share using another app"
            isEnabled = false
            setOnClickListener { shareUsingChooser() }
        }
        content.addView(otherShareButton, buttonLayout())

        val privacy = TextView(this).apply {
            text = "Privacy note: InstaClean does not promise anonymity. It removes URL query parameters from supported content links; Instagram may still identify activity through other means."
            textSize = 12f
            setTextColor(0xFF737B88.toInt())
            setPadding(0, dp(18), 0, 0)
        }
        content.addView(privacy)

        scroll.addView(content)
        setContentView(scroll)
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        setTextColor(0xFF30394A.toInt())
        setPadding(0, dp(12), 0, dp(8))
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )

    private fun buttonLayout() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(8) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val sharedText = when (intent.action) {
            Intent.ACTION_SEND -> intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            else -> null
        }
        if (!sharedText.isNullOrBlank()) {
            input.setText(sharedText)
            cleanCurrentInput()
        }
    }

    private fun cleanCurrentInput() {
        val result = InstagramUrlCleaner.clean(input.text.toString())
        cleanedUrl = result.cleanedUrl
        resultText.text = result.cleanedUrl ?: "No cleaned link available."
        statusText.text = result.message
        copyButton.isEnabled = result.success
        whatsappButton.isEnabled = result.success
        otherShareButton.isEnabled = result.success
    }

    private fun copyCleanedLink() {
        val value = cleanedUrl ?: return
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Clean Instagram link", value))
        Toast.makeText(this, "Cleaned link copied", Toast.LENGTH_SHORT).show()
    }

    private fun shareToWhatsApp() {
        val value = cleanedUrl ?: return
        val intent = shareIntent(value).apply { setPackage("com.whatsapp") }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "WhatsApp isn't available. Choose another sharing app.", Toast.LENGTH_LONG).show()
            shareUsingChooser()
        }
    }

    private fun shareUsingChooser() {
        val value = cleanedUrl ?: return
        startActivity(Intent.createChooser(shareIntent(value), "Share cleaned Instagram link"))
    }

    private fun shareIntent(value: String) = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, value)
    }
}
