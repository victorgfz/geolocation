package com.example.geolocation

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform