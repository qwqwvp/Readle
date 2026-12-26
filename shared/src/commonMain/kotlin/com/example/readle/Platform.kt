package com.example.readle

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
