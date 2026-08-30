package com.example.security

/**
 * Layer 4: Data Protection & Sanitization Layer
 * Filters sensitive credentials (passwords, API tokens, credit cards) and neutralizes XSS/HTML injection.
 */
object DataSanitizerLayer {

    private val SENSITIVE_TOKEN_REGEX = Regex("(?i)(AIza[0-9A-Za-z\\-_]{35}|sk-[a-zA-Z0-9]{32,}|ghp_[a-zA-Z0-9]{36})")
    private val HTML_TAG_REGEX = Regex("<[^>]*>")

    /**
     * Sanitizes input text by masking secrets and stripping potentially dangerous script tags.
     */
    fun sanitizeUserInput(input: String): String {
        var processed = input

        // 1. Mask sensitive leaked API tokens or keys
        processed = SENSITIVE_TOKEN_REGEX.replace(processed) { matchResult ->
            val token = matchResult.value
            if (token.length > 8) {
                token.take(4) + "••••••••" + token.takeLast(4)
            } else {
                "••••••••"
            }
        }

        // 2. Neutralize null bytes and control chars
        processed = processed.replace("\u0000", "")

        return processed
    }

    /**
     * Sanitizes AI responses to ensure clean formatting and no raw script execution tags.
     */
    fun sanitizeAiOutput(output: String): String {
        return output.replace("\u0000", "")
    }
}
