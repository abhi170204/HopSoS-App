package com.example.hopsos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SosDao {
    @Query("SELECT * FROM sos_packets ORDER BY timestamp DESC")
    fun observeAllPackets(): Flow<List<SosPacket>>

    @Query("SELECT EXISTS(SELECT 1 FROM sos_packets WHERE messageId = :id)")
    suspend fun exists(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPacket(packet: SosPacket): Long

    @Query("UPDATE sos_packets SET isSyncedToCloud = 1 WHERE messageId = :id")
    suspend fun markAsSynced(id: String): Int

    @Query("SELECT * FROM sos_packets WHERE isSyncedToCloud = 0")
    suspend fun getUnsyncedPackets(): List<SosPacket>
}