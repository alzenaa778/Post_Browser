package com.example.postbrowser.data.auth

data class Session(
    val userName: String,
    val accessToken: String,
    val expiresAtMillis: Long
) {
    fun isExpired(now: Long = System.currentTimeMillis()) = now >= expiresAtMillis

    // Supaya token tidak ikut tercetak di log
    override fun toString() = "Session(userName=$userName)"
}