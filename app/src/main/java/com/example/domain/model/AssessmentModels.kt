package com.example.domain.model

enum class AssessmentCategory {
    STRONG_WARNING_SIGNS,
    PAUSE_AND_VERIFY,
    NO_OBVIOUS_WARNING_SIGNS,
    NOT_ENOUGH_TO_ASSESS
}

enum class IndicatorType(val code: String) {
    OTP_OR_PIN_REQUEST("OTP_REQUEST"),
    URGENT_PAYMENT("URGENT_PAYMENT"),
    THREAT_OR_INTIMIDATION("THREAT_INTIMIDATION"),
    FAKE_KYC_OR_ACCOUNT_BLOCK("FAKE_KYC_BLOCK"),
    SUSPICIOUS_LINK("SUSPICIOUS_LINK"),
    APK_INSTALL_REQUEST("APK_INSTALL"),
    REMOTE_ACCESS_APP("REMOTE_ACCESS_APP"),
    AUTHORITY_IMPERSONATION("AUTHORITY_IMPERSONATION"),
    UNOFFICIAL_CHANNEL_SHIFT("UNOFFICIAL_CHANNEL"),
    PRIZE_OR_LOTTERY("PRIZE_LOTTERY"),
    SECRECY_PRESSURE("SECRECY_PRESSURE"),
    SENSITIVE_INFO_REQUEST("SENSITIVE_INFO_REQUEST"),
    URGENCY_PRESSURE("URGENCY_PRESSURE"),
    NON_HTTPS_URL("NON_HTTPS_URL"),
    IP_ADDRESS_URL("IP_ADDRESS_URL"),
    SHORTENED_URL("SHORTENED_URL"),
    LOOKALIKE_DOMAIN("LOOKALIKE_DOMAIN"),
    SUSPICIOUS_SUBDOMAIN("SUSPICIOUS_SUBDOMAIN"),
    UNUSUAL_URL_CHARS("UNUSUAL_URL_CHARS"),
    SUSPICIOUS_TLD("SUSPICIOUS_TLD")
}

enum class IndicatorSeverity(val weight: Int) {
    HIGH(3),
    MEDIUM(2),
    LOW(1)
}

data class DetectedIndicator(
    val type: IndicatorType,
    val title: String,
    val whySuspicious: String,
    val matchedExcerpt: String?,
    val verifyStep: String,
    val avoidStep: String,
    val severity: IndicatorSeverity
)

enum class ScanSourceType {
    MESSAGE,
    SCREENSHOT,
    LINK,
    CALL_SHIELD
}

data class MessageAssessment(
    val sourceType: ScanSourceType,
    val category: AssessmentCategory,
    val summary: String,
    val indicators: List<DetectedIndicator>,
    val verifySteps: List<String>,
    val avoidSteps: List<String>,
    val limitations: String,
    val aiExplanation: AiScamExplanation? = null
)

data class AiIndicatorExplanation(
    val indicator: String,
    val explanation: String
)

data class AiScamExplanation(
    val category: AssessmentCategory,
    val shortExplanation: String,
    val detectedIndicators: List<AiIndicatorExplanation>,
    val recommendedVerificationSteps: List<String>,
    val thingsToAvoid: List<String>,
    val confidenceDescription: String,
    val limitations: String,
    val modelUsed: String
)

data class LinkInspectionResult(
    val originalInput: String,
    val normalizedUrl: String,
    val scheme: String,
    val host: String,
    val registrableDomain: String,
    val subdomains: List<String>,
    val usesHttps: Boolean,
    val category: AssessmentCategory,
    val indicators: List<DetectedIndicator>,
    val verifySteps: List<String>,
    val avoidSteps: List<String>,
    val liveReputationNotice: String
)

data class CallShieldQuestion(
    val id: String,
    val question: String,
    val whyItMatters: String,
    val highRisk: Boolean
)
