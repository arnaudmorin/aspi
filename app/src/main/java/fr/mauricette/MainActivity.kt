package fr.mauricette

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

private const val TIMEOUT_MS = 4000
private const val RETRY_MS = 3000L

class MainActivity : Activity() {

    private val robotUrl by lazy { getString(R.string.robot_url) }
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var webView: WebView
    private lateinit var statusView: View
    private lateinit var statusTitle: TextView
    private lateinit var statusHelp: View

    private var started = false
    private var checking = false
    private var pageLoaded = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        webView = findViewById(R.id.web)
        statusView = findViewById(R.id.status)
        statusTitle = findViewById(R.id.status_title)
        statusHelp = findViewById(R.id.status_help)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = RobotClient()
    }

    override fun onStart() {
        super.onStart()
        started = true
        webView.onResume()
        checkRobot()
    }

    override fun onStop() {
        started = false
        handler.removeCallbacksAndMessages(null)
        webView.onPause()
        super.onStop()
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.visibility == View.VISIBLE && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    private fun checkRobot() {
        if (checking) return
        checking = true
        thread {
            val reachable = isReachable()
            runOnUiThread {
                checking = false
                if (started) {
                    if (reachable) showRobot() else showOffline()
                }
            }
        }
    }

    private fun isReachable(): Boolean = try {
        val connection = URL(robotUrl).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        try {
            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    } catch (e: IOException) {
        false
    }

    private fun showRobot() {
        if (pageLoaded) {
            statusView.visibility = View.GONE
            webView.visibility = View.VISIBLE
        } else {
            pageLoaded = true
            statusTitle.setText(R.string.connecting)
            statusHelp.visibility = View.GONE
            webView.loadUrl(robotUrl)
        }
    }

    private fun showOffline() {
        webView.visibility = View.INVISIBLE
        statusView.visibility = View.VISIBLE
        statusTitle.setText(R.string.offline_title)
        statusHelp.visibility = View.VISIBLE
        handler.removeCallbacksAndMessages(null)
        if (started) handler.postDelayed(::checkRobot, RETRY_MS)
    }

    private inner class RobotClient : WebViewClient() {

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            if (request.url.host == Uri.parse(robotUrl).host) return false
            try {
                startActivity(Intent(Intent.ACTION_VIEW, request.url))
            } catch (e: ActivityNotFoundException) {
                // No browser installed: ignore the link.
            }
            return true
        }

        override fun onPageFinished(view: WebView, url: String) {
            if (pageLoaded) showRobot()
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            if (request.isForMainFrame) {
                pageLoaded = false
                showOffline()
            }
        }
    }
}
