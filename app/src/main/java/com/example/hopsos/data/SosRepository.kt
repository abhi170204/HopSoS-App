package com.example.hopsos.data

import com.example.hopsos.network.HopSosApiClient
import com.example.hopsos.network.MeshNetworkManager
import kotlinx.coroutines.flow.Flow

class SosRepository(
    private val sosDao: SosDao,
    private val meshManager: MeshNetworkManager
) {
    private val maxHops = 5
    val allPackets: Flow<List<SosPacket>> = sosDao.observeAllPackets()

    suspend fun dispatchLocalSos(packet: SosPacket, hasInternet: Boolean) {
        sosDao.insertPacket(packet)
        if (hasInternet && HopSosApiClient.uploadPacket(packet)) {
            sosDao.markAsSynced(packet.messageId)
        }
        meshManager.broadcastPacket(packet)
    }

    suspend fun handleIncomingPacket(packet: SosPacket, hasInternet: Boolean) {
        if (sosDao.exists(packet.messageId)) return
        sosDao.insertPacket(packet)

        if (hasInternet && HopSosApiClient.uploadPacket(packet)) {
            sosDao.markAsSynced(packet.messageId)
        }

        if (packet.hopCount < maxHops) {
            val relayed = packet.copy(hopCount = packet.hopCount + 1)
            meshManager.broadcastPacket(relayed)
        }
    }

    // Automatically called when the phone regains 4G/5G or Wi-Fi
    suspend fun flushOfflineQueue() {
        val pending = sosDao.getUnsyncedPackets()
        for (packet in pending) {
            if (HopSosApiClient.uploadPacket(packet)) {
                sosDao.markAsSynced(packet.messageId)
            }
        }
    }
}