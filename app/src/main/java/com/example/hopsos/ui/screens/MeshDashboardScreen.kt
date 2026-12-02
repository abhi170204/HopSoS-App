package com.example.hopsos.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hopsos.data.SosPacket
import com.example.hopsos.ui.theme.SignalAmber
import com.example.hopsos.ui.theme.SignalEmerald
import com.example.hopsos.ui.theme.SignalRed
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeshDashboardScreen(
    packets: List<SosPacket>,
    peerCount: Int,
    isRadioActive: Boolean,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onNavigateProfile: () -> Unit,
    onSendSos: (type: String, note: String) -> Unit
) {
    var selectedType by remember { mutableStateOf("MEDICAL") }
    var noteText by remember { mutableStateOf("") }
    val categories = listOf("MEDICAL", "FLOOD", "FIRE", "TRAPPED")

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isRadioActive) SignalEmerald else SignalAmber)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "HOPSOS // GRID",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                if (isRadioActive) "P2P RADIO ONLINE • $peerCount PEERS" else "RADIO STANDBY",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateProfile) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile Dashboard",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Switch Theme"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Live Tactical Map
            item {
                OfflineMapCard(packets = packets, isDarkTheme = isDarkTheme)
            }

            // 2. SOS Transmitter Console
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "EMERGENCY BEACON TRANSMITTER",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                val active = selectedType == cat
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedType = cat },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) SignalRed else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (active) SignalRed else MaterialTheme.colorScheme.outline)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            cat,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("Landmark, people count, injuries...", fontSize = 13.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                onSendSos(selectedType, noteText.ifBlank { "Immediate assistance required." })
                                noteText = ""
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SignalRed)
                        ) {
                            Icon(Icons.Rounded.Sensors, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "BROADCAST OFFLINE SOS",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3. Mesh Packet Log Header
            item {
                Text(
                    "MESH PACKET LOG (${packets.size})",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 4. Relayed SOS Feed
            items(packets, key = { it.messageId }) { packet ->
                PacketLogItem(packet)
            }
        }
    }
}

@Composable
private fun PacketLogItem(packet: SosPacket) {
    val timeStr = remember(packet.timestamp) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(packet.timestamp))
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "[${packet.emergencyType}] ${packet.senderName}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SignalRed
                )
                Text(
                    "$timeStr • HOP ${packet.hopCount}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(packet.message, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (packet.isSyncedToCloud) "● GATEWAY SYNCED" else "○ LOCAL MESH RELAY",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = if (packet.isSyncedToCloud) SignalEmerald else SignalAmber
            )
        }
    }
}
