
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
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val bg = Color.rgb(23, 19, 31)
    private val card = Color.rgb(40, 34, 49)
    private val accent = Color.rgb(197, 44, 145)
    private val muted = Color.rgb(194, 181, 204)

    override fun onCreate(savedInstanceState: Bundle?) {

        // Select the appropriate theme before creating the Activity.
        val isShare = intent?.action == Intent.ACTION_SEND ||
                intent?.action == Intent.ACTION_PROCESS_TEXT

        setTheme(if (isShare) R.style.ShareTheme else R.style.AppTheme)

        super.onCreate(savedInstanceState)

        if (isShare) {
            window.setBackgroundDrawableResource(android.R.color.transparent)
            window.decorView.setBackgroundColor(Color.TRANSPARENT)
            handleIncomingShare(intent)
        } else {
            showWelcomeScreen()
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

        clipboard.setPrimaryClip(
            ClipData.newPlainText("Clean Instagram URL", url)
        )
    }

    private fun showCopiedToast() {

        Toast.makeText(
            this,
            "✓ Copied",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showError(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show()

        finish()
    }

    // ---------------- WELCOME SCREEN ----------------

    private fun showWelcomeScreen() {

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(22), dp(28), dp(22), dp(24))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }

        // Logo
        val logo = TextView(this).apply {
            text = "✦"
            textSize = 42f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(accent, 22f)
        }

        val logoContainer = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(logo, LinearLayout.LayoutParams(dp(76), dp(76)))
        }

        root.addView(logoContainer)

        root.addView(
            text(
                "InstaClean",
                30f,
                Color.WHITE,
                Typeface.BOLD,
                Gravity.CENTER
            ),
            margin(top = 14, bottom = 5)
        )

        root.addView(
            text(
                "Clean links. Share with confidence.",
                14f,
                muted,
                gravity = Gravity.CENTER
            ),
            margin(bottom = 28)
        )

        // Instructions card
        val instructionCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            background = rounded(card, 20f)
        }

        instructionCard.addView(
            text("How it works", 19f, Color.WHITE, Typeface.BOLD),
            margin(bottom = 20)
        )

        addStep(
            instructionCard,
            "01",
            "◎",
            "Open Instagram",
            "Find the Reel or post you want to share."
        )

        addStep(
            instructionCard,
            "02",
            "↗",
            "Tap Share",
            "Choose InstaClean from the sharing panel."
        )

        addStep(
            instructionCard,
            "03",
            "✓",
            "Copied automatically",
            "Your cleaned link is ready to paste."
        )

        root.addView(
            instructionCard,
            margin(bottom = 20)
        )

        // Privacy note
        val privacyCard = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            background = rounded(
                Color.rgb(34, 48, 42),
                16f
            )
        }

        privacyCard.addView(
            text("✓", 23f, Color.rgb(120, 220, 155), Typeface.BOLD),
            LinearLayout.LayoutParams(dp(36), dp(36))
        )

        val privacyText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        privacyText.addView(
            text("Simple and private", 15f, Color.WHITE, Typeface.BOLD)
        )

        privacyText.addView(
            text(
                "No account required. Links are processed on your device.",
                12f,
                muted
            )
        )

        privacyCard.addView(
            privacyText,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        root.addView(privacyCard)

        root.addView(
            text(
                "ONE TAP. CLEAN LINK. READY TO SHARE.",
                11f,
                muted,
                Typeface.BOLD,
                Gravity.CENTER
            ),
            margin(top = 25, bottom = 8)
        )

        setContentView(scroll)
    }

    private fun addStep(
        parent: LinearLayout,
        number: String,
        symbol: String,
        heading: String,
        description: String
    ) {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val icon = TextView(this).apply {
            text = symbol
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(
                Color.rgb(75, 48, 83),
                14f
            )
        }

        row.addView(
            icon,
            LinearLayout.LayoutParams(dp(52), dp(52))
        )

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, 0, 0)
        }

        content.addView(
            text("$number  $heading", 15f, Color.WHITE, Typeface.BOLD)
        )

        content.addView(
            text(description, 12f, muted),
            margin(top = 4)
        )

        row.addView(
            content,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        parent.addView(row)

        if (number != "03") {
            val divider = View(this).apply {
                setBackgroundColor(Color.rgb(67, 59, 76))
            }

            val params = LinearLayout.LayoutParams(
                -1,
                dp(1)
            ).apply {
                topMargin = dp(16)
                bottomMargin = dp(16)
                marginStart = dp(66)
            }

            parent.addView(divider, params)
        }
    }

    // ---------------- UI HELPERS ----------------

    private fun text(
        value: String,
        size: Float,
        color: Int,
        style: Int = Typeface.NORMAL,
        gravity: Int = Gravity.START
    ): TextView {

        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = Typeface.create("sans-serif", style)
            this.gravity = gravity
        }
    }

    private fun rounded(
        color: Int,
        radius: Float
    ): GradientDrawable {

        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius.toInt()).toFloat()
        }
    }

    private fun margin(
        top: Int = 0,
        bottom: Int = 0
    ): LinearLayout.LayoutParams {

        return LinearLayout.LayoutParams(
            -1,
            -2
        ).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
