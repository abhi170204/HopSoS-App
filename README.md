# 🚨 HopSOS - Offline Emergency Mesh Network

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://www.android.com)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange.svg)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**HopSOS** is a decentralized, off-grid emergency communication and mesh networking app designed for disaster zones, remote areas, and cellular blackouts. It allows users to connect peer-to-peer over Bluetooth, Wi-Fi Direct, and Local Wi-Fi without needing any internet connection, cellular service, or pre-existing infrastructure.

---

## ✨ Key Features

- **🌐 Decentralized Mesh Routing**: Automatically discovers nearby peer nodes and relays emergency packets across multiple hops to extend communication range.
- **🚨 Emergency Beacon Transmitter**: Instantly broadcast SOS alerts categorized by emergency type (`MEDICAL`, `FLOOD`, `FIRE`, `TRAPPED`) along with custom notes and GPS coordinates.
- **🎯 Tactical Offline Radar & Map**: Visualizes surrounding mesh nodes and SOS distress signals in real-time on an interactive offline canvas radar map.
- **👤 Offline Emergency Profile**: Store critical medical information (Blood Group, Emergency Contacts, Allergies) locally on the device for offline first-responders.
- **🔒 Secure Authentication & Local DB**: Room database persistence with offline account management.
- **🎨 Modern UI**: Built entirely with **Jetpack Compose** supporting dark/light themes.

---

## 🛠️ Tech Stack

- **UI**: Jetpack Compose, Material 3, Navigation Compose
- **Concurrency**: Kotlin Coroutines & Flow
- **Mesh & Connectivity**: Google Nearby Connections API (`Strategy.P2P_CLUSTER`), Fused Location Provider
- **Local Persistence**: Room Database, Android SharedPreferences
- **Graphics & Rendering**: HTML5 Canvas / Leaflet Tactical Radar UI
