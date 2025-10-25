package com.example.testkotlinmultiplatform

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform