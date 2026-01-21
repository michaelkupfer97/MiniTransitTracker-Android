# MiniTransitTracker 🚆📍

MiniTransitTracker is a native Android application that provides real-time public transport information using the Swiss OpenData Transport API.

The app allows users to:
- View live station departure boards
- Search routes from A to B (connections)
- Automatically detect the nearest station using GPS
- Display real-time departures, arrivals, durations, and transit lines

## ✨ Features
- Stationboard search by station name
- Route planning between two locations (A → B)
- GPS-based nearest station detection
- Clean UI using RecyclerView
- Error handling and loading states
- REST API integration with Retrofit

## 🛠 Tech Stack
- **Language:** Java
- **Platform:** Android
- **Networking:** Retrofit + Gson
- **UI:** RecyclerView, Adapters
- **Location:** FusedLocationProviderClient (GPS)
- **Architecture:** Separation of concerns (API / Model / UI)

## 🌍 Data Source
- Swiss Open Transport Data API  
  https://transport.opendata.ch

## 📱 Screens
- Stationboard view
- Route connections list
- GPS-based autofill for origin station

## 🚀 What this project demonstrates
- Working with real-world REST APIs
- Handling asynchronous network calls
- Location permissions and GPS integration
- Clean Android project structure
- Building production-like features in a junior-level project

---

Built as a learning and portfolio project.
