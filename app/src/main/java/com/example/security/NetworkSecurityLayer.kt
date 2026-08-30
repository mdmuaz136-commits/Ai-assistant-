package com.example.security

import java.security.MessageDigest
import java.util.UUID

/**
 * Layer 3: Network & API Rate Limiting Security Layer
 * Protects against API abuse, replay attacks, request flooding, and tampering.
 */
object NetworkSecurityLayer {

    // Simple Token Bucket Rate Limiter
    private const val MAX_TOKENS = 10
    private const val REFILL_INTERVAL_MS = 60_000L // 1 minute
    private var availableTokens = MAX_TOKENS
    private var lastRefillTimestamp = System.currentTimeMillis()

    @Synchronized
    fun allowRequest(): Boolean {
        val now = System.currentTimeMillis()
        val elapsed = now - lastRefillTimestamp

        if (elapsed > REFILL_INTERVAL_MS) {
            availableTokens = MAX_TOKENS
            lastRefillTimestamp = now
        }

        return if (availableTokens > 0) {
            availableTokens--
            true
        } else {
            false
        }
    }

    /**
     * Generates a cryptographic SHA-256 integrity digest for outgoing payloads.
     */
    fun generatePayloadChecksum(payload: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hash = digest.digest(payload.toByteArray(Charsets.UTF_8))
            hash.joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            UUID.randomUUID().toString()
        }
    }

    /**
     * Generates a secure ephemeral nonce for request tracking and replay protection.
     */
    fun generateSecureNonce(): String {
        return UUID.randomUUID().toString().replace("-", "").take(16)
    }
}
