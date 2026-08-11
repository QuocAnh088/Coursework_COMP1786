package com.example.mhikeapp

data class Hike(
    val id: Long = 0,
    val name: String,
    val location: String,
    val date: String,
    val parking: String,       // "Yes" or "No"
    val length: Double,        // Trip length (km)
    val difficulty: String,    // "Easy", "Medium", "High"
    val description: String?,  // Optional (nullable)
    val weather: String?,      // Additional Field 1 (Weather)
    val estimatedTime: String? // Additional 2 schools (Estimated timeline)
)