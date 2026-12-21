package com.example.core.security

/**
 * Automatically redacts sensitive personal identifiers (OTPs, phone numbers, card/account numbers,
 * Aadhaar-like 12-digit numbers, and UPI PIN digits) before a user shares a scanned excerpt with family.
 */
object PrivacyRedactor {

    private val cardOrAccountRegex = Regex("""\b(?:\d[ -]*?){13,18}\b""")
    private val aadhaarRegex = Regex("""\b\d{4}[ -]\d{4}[ -]\d{4}\b""")
    private val phoneRegex = Regex("""(?:\+?91[\s-]?)?\b[6-9]\d{9}\b""")
    private val otpValueRegex = Regex("""\b(otp|pin|mpin|cvv|code|passcode)([\s:=-]{1,4})(\d{3,8})\b""", RegexOption.IGNORE_CASE)
    private val panRegex = Regex("""\b[A-Z]{5}\d{4}[A-Z]\b""")
    private val emailRegex = Regex("""\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b""")

    fun redactSensitiveInfo(rawText: String): String {
        var result = rawText
        result = otpValueRegex.replace(result) { match ->
            "${match.groupValues[1]}${match.groupValues[2]}[REDACTED_CODE]"
        }
        result = cardOrAccountRegex.replace(result, "[REDACTED_NUMBER]")
        result = aadhaarRegex.replace(result, "[REDACTED_ID]")
        result = panRegex.replace(result, "[REDACTED_PAN]")
        result = phoneRegex.replace(result, "[REDACTED_PHONE]")
        result = emailRegex.replace(result, "[REDACTED_EMAIL]")
        return result
    }
}
