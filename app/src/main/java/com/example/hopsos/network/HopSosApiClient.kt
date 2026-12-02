package com.example.hopsos.network

import com.google.gson.Gson
import com.example.hopsos.data.SosPacket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object HopSosApiClient {
    // Paste your exact Render URL here (do not put a "/" at the end)
    private const val SERVER_URL = "https://hopsos-api.onrender.com"
    private val gson = Gson()

    suspend fun uploadPacket(packet: SosPacket): Boolean = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val endpoint = URL("$SERVER_URL/api/sos")
            conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                connectTimeout = 15000 // 15s timeout to allow Render free tier to wake up
                readTimeout = 15000
                doOutput = true
            }

            val jsonBody = gson.toJson(packet)
            conn.outputStream.use { output ->
                output.write(jsonBody.toByteArray(Charsets.UTF_8))
            }

            conn.responseCode in 200..299
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            conn?.disconnect()
        }
    }
}