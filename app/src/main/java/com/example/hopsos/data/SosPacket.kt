package com.example.hopsos.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "sos_packets")
data class SosPacket(
    @PrimaryKey val messageId: String = UUID.randomUUID().toString(),
    val senderName: String,
    val emergencyType: String, // "MEDICAL", "FLOOD", "FIRE", "TRAPPED"
    val message: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val hopCount: Int = 0,
    val isSyncedToCloud: Boolean = false
)