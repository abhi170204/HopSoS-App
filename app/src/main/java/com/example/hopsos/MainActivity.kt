package com.example.hopsos

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.example.hopsos.data.AppDatabase
import com.example.hopsos.data.SosPacket
import com.example.hopsos.data.SosRepository
import com.example.hopsos.network.MeshNetworkManager
import com.example.hopsos.ui.screens.MeshDashboardScreen
import com.example.hopsos.ui.theme.HopsosTheme
import com.google.android.gms.location.LocationServices
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var meshManager: MeshNetworkManager
    private lateinit var repository: SosRepository
    private var lastLat = 22.5726
    private var lastLng = 88.3639

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.all { it }) {
            meshManager.startNode("Node-${Build.MODEL}")
            fetchLastLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        meshManager = MeshNetworkManager(this) { incomingPacket ->
            lifecycleScope.launch {
                repository.handleIncomingPacket(incomingPacket, isOnline())
            }
        }
        repository = SosRepository(db.sosDao(), meshManager)
        requestMeshPermissions()
        meshManager.startNode("Node-${Build.MODEL}")

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemDark) }
            val packets by repository.allPackets.collectAsState(initial = emptyList())
            val peerCount by meshManager.peerCount.collectAsState()
            val radioActive by meshManager.isRadioActive.collectAsState()

            HopsosTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Screen.Splash.route) {
                    composable(Screen.Splash.route) { _: NavBackStackEntry ->
                        SplashScreen(navController = navController)
                    }
                    composable(Screen.Login.route) { _: NavBackStackEntry ->
                        LoginScreen(navController = navController)
                    }
                    composable(Screen.Register.route) { _: NavBackStackEntry ->
                        RegisterScreen(navController = navController)
                    }
                    composable(Screen.Radar.route) { _: NavBackStackEntry ->
                        MeshDashboardScreen(
                            packets = packets,
                            peerCount = peerCount,
                            isRadioActive = radioActive,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = { isDarkTheme = !isDarkTheme },
                            onNavigateProfile = { navController.navigate(Screen.Profile.route) },
                            onSendSos = { type, note ->
                                val packet = SosPacket(
                                    senderName = Build.MODEL,
                                    emergencyType = type,
                                    message = note,
                                    latitude = lastLat,
                                    longitude = lastLng
                                )
                                lifecycleScope.launch {
                                    repository.dispatchLocalSos(packet, isOnline())
                                }
                            }
                        )
                    }
                    composable(Screen.Profile.route) { _: NavBackStackEntry ->
                        ProfileScreen(navController = navController)
                    }
                }
            }
        }
    }

    private fun requestMeshPermissions() {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            perms.add(Manifest.permission.BLUETOOTH_CONNECT)
            perms.add(Manifest.permission.BLUETOOTH_SCAN)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    @SuppressLint("MissingPermission")
    private fun fetchLastLocation() {
        LocationServices.getFusedLocationProviderClient(this).lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    lastLat = loc.latitude
                    lastLng = loc.longitude
                }
            }
    }

    private fun isOnline(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onDestroy() {
        meshManager.stopNode()
        super.onDestroy()
    }
    private fun observeNetworkRestoration() {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                lifecycleScope.launch {
                    repository.flushOfflineQueue()
                }
            }
        })
    }
}
