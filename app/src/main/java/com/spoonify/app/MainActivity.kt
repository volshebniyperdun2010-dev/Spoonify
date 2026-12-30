package com.spoonify.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.spoonify.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Core web engine setup -----------------------------------------
        val settings = binding.webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true      // keeps the login session alive
        settings.databaseEnabled = true
        settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
        settings.useWideViewPort = true        // desktop-style layout on phones
        settings.setSupportZoom(true)
        settings.builtInZoomControls = true    // pinch to zoom when needed
        settings.displayZoomControls = false   // no ugly +/- buttons, just gesture

        // --- Desktop user agent --------------------------------------------
        // The whole trick: Spotify's servers detect mobile browsers by User-Agent
        // and serve a stripped-down experience. Pretending to be desktop Chrome on
        // Windows makes open.spotify.com deliver the full computer web player —
        // including features that are premium-only in the phone app (unlimited
        // skips, playlist sorting/queue editing, etc.).
        settings.userAgentString = DESKTOP_UA

        binding.swipeRefresh.setColorSchemeColors(SPOTIFY_GREEN)
        binding.swipeRefresh.setProgressBackgroundColorSchemeColor(SPOTIFY_BLACK_LIGHT)
        binding.swipeRefresh.setOnRefreshListener { binding.webView.reload() }

        binding.webView.setWebViewClient(SpoonifyWebViewClient())
        binding.webView.webChromeClient = WebChromeClient() // lets video/DRM pages work
        binding.progressbar.visibility = View.GONE

        if (savedInstanceState != null) {
            binding.webView.restoreState(savedInstanceState)
        } else {
            binding.webView.loadUrl(HOME_URL)
        }
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()
    }

    override fun onPause() {
        binding.webView.onPause()
        // Persist cookies (the login session) before the process can be killed.
        android.webkit.CookieManager.getInstance().flush()
        super.onPause()
    }

    override fun onDestroy() {
        binding.webView.destroy()
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        when {
            binding.swipeRefresh.isRefreshing -> binding.swipeRefresh.isRefreshing = false
            binding.webView.canGoBack() -> binding.webView.goBack()
            else -> super.onBackPressed()
        }
    }

    private inner class SpoonifyWebViewClient : WebViewClient() {

        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
            binding.progressbar.visibility = View.VISIBLE
            super.onPageStarted(view, url, favicon)
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            binding.progressbar.visibility = View.GONE
            // Flush right after load so the session survives even an abrupt kill.
            android.webkit.CookieManager.getInstance().flush()
            super.onPageFinished(view, url)
        }

        @Deprecated("Deprecated in Java")
        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            // Keep navigation inside the app; only open external schemes (mailto:, etc.) outside.
            val url = request?.url ?: return false
            if (!url.scheme.startsWith("http")) {
                startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, url))
                return true
            }
            return false
        }
    }

    companion object {
        const val HOME_URL = "https://open.spotify.com/"

        // A realistic desktop Chrome user agent. Any desktop UA would do, but a
        // real one avoids bot-detection quirks on Spotify's edge servers.
        const val DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

        const val SPOTIFY_GREEN = 0xFF1DB954.toInt()
        const val SPOTIFY_BLACK_LIGHT = 0xFF121212.toInt()
    }
}