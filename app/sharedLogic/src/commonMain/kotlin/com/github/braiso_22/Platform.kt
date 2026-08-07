package com.github.braiso_22

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform