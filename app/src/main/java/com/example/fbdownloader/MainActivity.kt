package com.example.fbdownloader

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.widget.*
import android.view.ViewGroup
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var link: EditText
    private val home = "https://fdown.net/index.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12,12,12,0); setBackgroundColor(Color.WHITE) }
        link = EditText(this).apply { hint = "Paste Facebook video or Reel link"; singleLine = true }
        root.addView(link, LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        fun button(label: String, action: () -> Unit) {
            bar.addView(Button(this).apply { text = label; setOnClickListener { action() } },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
        button("Paste") {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            link.setText(cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty())
        }
        button("Open link") { openSubmittedLink() }
        button("Home") { web.loadUrl(home) }
        root.addView(bar)
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        handleIntent(intent)
        if (savedInstanceState == null) web.loadUrl(home)
    }

    private fun openSubmittedLink() {
        val url = link.text.toString().trim()
        if (url.startsWith("https://") && (url.contains("facebook.com/") || url.contains("fb.watch/"))) {
            val encoded = android.net.Uri.encode(url)
            web.loadUrl("https://fdown.net/index.php")
            web.postDelayed({
                web.evaluateJavascript("(function(){var e=document.querySelector('input[type=url],input[name=URL],input[type=text]');if(e){e.value=decodeURIComponent('$encoded');e.dispatchEvent(new Event('input',{bubbles:true}));}})();", null)
            }, 1200)
        } else Toast.makeText(this, "Enter a valid Facebook HTTPS link", Toast.LENGTH_SHORT).show()
    }

    private fun handleIntent(intent: Intent?) {
        val shared = when (intent?.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
            Intent.ACTION_VIEW -> intent.dataString
            else -> null
        }
        if (!shared.isNullOrBlank()) { link.setText(shared); }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); handleIntent(intent) }
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
