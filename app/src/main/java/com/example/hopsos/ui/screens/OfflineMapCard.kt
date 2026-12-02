package com.example.hopsos.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.hopsos.data.SosPacket

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OfflineMapCard(packets: List<SosPacket>, isDarkTheme: Boolean) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(isDarkTheme, webViewRef) {
        val mode = if (isDarkTheme) "dark" else "light"
        webViewRef?.evaluateJavascript("setMapTheme('$mode');", null)
    }

    Surface(
        modifier = Modifier.fillMaxWidth().height(210.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            val mode = if (isDarkTheme) "dark" else "light"
                            view?.evaluateJavascript("setMapTheme('$mode');", null)
                        }
                    }
                    loadUrl("file:///android_asset/offline_map.html")
                    webViewRef = this
                }
            },
            update = { view ->
                packets.forEach { p ->
                    val safeLabel = "${p.emergencyType}: ${p.senderName}".replace("'", "")
                    view.evaluateJavascript(
                        "plotPin('${p.messageId}', ${p.latitude}, ${p.longitude}, '$safeLabel', ${p.hopCount});",
                        null
                    )
                }
            }
        )
    }
}