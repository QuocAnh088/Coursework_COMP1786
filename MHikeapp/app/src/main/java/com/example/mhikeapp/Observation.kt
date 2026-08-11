package com.example.mhikeapp

data class Observation(
    val id: Long = 0,
    val hikeId: Long,          // Key out of connect to Hikes table
    val observation: String,
    val time: String,
    val comments: String?      // Optional (nullable)
)