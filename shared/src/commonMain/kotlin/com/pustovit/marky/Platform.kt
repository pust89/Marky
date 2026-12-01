package com.pustovit.marky

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform