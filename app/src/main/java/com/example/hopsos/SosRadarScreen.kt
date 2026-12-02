package com.example.hopsos

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.hopsos.data.SosPacket
import com.example.hopsos.network.MeshNetworkManager

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SosRadarScreen(navController: NavController) {
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("HopSOS_Prefs", Context.MODE_PRIVATE)
    val currentUser = sharedPreferences.getString("current_user", "HopSOS_Node") ?: "HopSOS_Node"

    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val meshManager = remember {
        MeshNetworkManager(
            context = context,
            onPacketReceived = { packet ->
                webViewRef?.post {
                    val js = "addSosMarker(${packet.latitude}, ${packet.longitude}, '${packet.senderName}', '${packet.emergencyType}', '${packet.message}', ${packet.hopCount});"
                    webViewRef?.evaluateJavascript(js, null)
                }
            }
        )
    }

    val peerCount by meshManager.peerCount.collectAsState()

    LaunchedEffect(Unit) {
        meshManager.startNode(currentUser)
    }

    DisposableEffect(Unit) {
        onDispose { meshManager.stopNode() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Status Bar with Profile Icon
        Surface(color = Color(0xFF0F172A), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "HopSOS Radar",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Connected Nodes: $peerCount",
                        color = Color(0xFF22C55E),
                        fontSize = 12.sp
                    )
                }

                // Profile Button
                IconButton(
                    onClick = { navController.navigate(Screen.Profile.route) },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E293B))
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profile Dashboard",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // OpenStreetMap + Leaflet.js View
        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    loadUrl("file:///android_asset/sos_map.html")
                    webViewRef = this
                }
            }
        )

        // Emergency SOS Broadcast Button
        Button(
            onClick = {
                val mySos = SosPacket(
                    senderName = currentUser,
                    emergencyType = "MEDICAL",
                    message = "Emergency assistance needed! Offline node.",
                    latitude = 22.5726,
                    longitude = 88.3639
                )
                meshManager.broadcastPacket(mySos)
                webViewRef?.evaluateJavascript(
                    "addSosMarker(${mySos.latitude}, ${mySos.longitude}, '${mySos.senderName}', '${mySos.emergencyType}', '${mySos.message}', 0);",
                    null
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp)
        ) {
            Text(
                text = "SEND OFFLINE SOS",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
