package org.mobile.resortmanagement

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform