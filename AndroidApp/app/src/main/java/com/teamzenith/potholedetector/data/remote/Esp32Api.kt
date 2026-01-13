package com.teamzenith.potholedetector.data.remote

import retrofit2.http.GET

interface Esp32Api {
    @GET("/status")
    suspend fun getStatus(): Esp32StatusResponse

    @GET("/events")
    suspend fun getEvents(): List<Esp32Event>
}

data class Esp32StatusResponse(val status: String, val uptime: Long)
data class Esp32Event(val id: String, val severity: Float, val timestamp: Long)
