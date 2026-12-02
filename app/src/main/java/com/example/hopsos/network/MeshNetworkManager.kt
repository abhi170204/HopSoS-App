package com.example.hopsos.network

import android.content.Context
import com.example.hopsos.data.SosPacket
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.*
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.nio.charset.StandardCharsets

class MeshNetworkManager(
    context: Context,
    private val onPacketReceived: (SosPacket) -> Unit
) {
    private val client = Nearby.getConnectionsClient(context)
    private val serviceId = "com.example.hopsos.GRID_V1"
    private val strategy = Strategy.P2P_CLUSTER
    private val gson = Gson()
    private val activePeers = mutableSetOf<String>()

    private val _peerCount = MutableStateFlow(0)
    val peerCount: StateFlow<Int> = _peerCount

    private val _isRadioActive = MutableStateFlow(false)
    val isRadioActive: StateFlow<Boolean> = _isRadioActive

    fun startNode(nodeAlias: String) {
        val advOptions = AdvertisingOptions.Builder().setStrategy(strategy).build()
        val discOptions = DiscoveryOptions.Builder().setStrategy(strategy).build()

        client.startAdvertising(nodeAlias, serviceId, lifecycleCallback, advOptions)
        client.startDiscovery(serviceId, discoveryCallback, discOptions)
        _isRadioActive.value = true
    }

    private val discoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            client.requestConnection("GridNode", endpointId, lifecycleCallback)
        }
        override fun onEndpointLost(endpointId: String) {
            activePeers.remove(endpointId)
            _peerCount.value = activePeers.size
        }
    }

    private val lifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            client.acceptConnection(endpointId, payloadCallback)
        }
        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                activePeers.add(endpointId)
                _peerCount.value = activePeers.size
            }
        }
        override fun onDisconnected(endpointId: String) {
            activePeers.remove(endpointId)
            _peerCount.value = activePeers.size
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            val json = String(bytes, StandardCharsets.UTF_8)
            runCatching { gson.fromJson(json, SosPacket::class.java) }
                .onSuccess { onPacketReceived(it) }
        }
        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    fun broadcastPacket(packet: SosPacket) {
        if (activePeers.isEmpty()) return
        val bytes = gson.toJson(packet).toByteArray(StandardCharsets.UTF_8)
        client.sendPayload(activePeers.toList(), Payload.fromBytes(bytes))
    }

    fun stopNode() {
        client.stopAdvertising()
        client.stopDiscovery()
        client.stopAllEndpoints()
        activePeers.clear()
        _peerCount.value = 0
        _isRadioActive.value = false
    }
}