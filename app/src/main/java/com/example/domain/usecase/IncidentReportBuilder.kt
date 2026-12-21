package com.example.domain.usecase

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FraudIncidentReport(
    val generatedAtIso: String,
    val transcriptSummary: String,
    val suspectedType: String,
    val detectedAmounts: List<String>,
    val detectedPhones: List<String>,
    val detectedUpiHandles: List<String>,
    val immediateSteps: List<String>,
    val callScriptFor1930: String,
    val evidenceChecklist: List<String>
) {
    fun toShareableText(): String = buildString {
        appendLine("KAVACH — CYBER FRAUD INCIDENT DRAFT")
        appendLine("Generated: $generatedAtIso")
        appendLine("Note: Independent user-prepared draft for reporting to 1930 / cybercrime.gov.in / your bank.")
        appendLine()
        appendLine("Suspected Category: $suspectedType")
        if (detectedAmounts.isNotEmpty()) appendLine("Amount(s) Mentioned: ${detectedAmounts.joinToString(", ")}")
        if (detectedPhones.isNotEmpty()) appendLine("Phone Number(s) Mentioned: ${detectedPhones.joinToString(", ")}")
        if (detectedUpiHandles.isNotEmpty()) appendLine("UPI ID(s) Mentioned: ${detectedUpiHandles.joinToString(", ")}")
        appendLine()
        appendLine("What Happened (User Description):")
        appendLine(transcriptSummary)
        appendLine()
        appendLine("Immediate First-Minute Actions:")
        immediateSteps.forEachIndexed { i, step -> appendLine("${i + 1}. $step") }
        appendLine()
        appendLine("Details to Keep Ready for 1930 & cybercrime.gov.in:")
        evidenceChecklist.forEach { appendLine("☐ $it") }
    }
}

/**
 * Builds an instant offline structured incident draft & 1930 call script from voice/typed fraud descriptions.
 */
object IncidentReportBuilder {

    private val amountRegex = Regex("""(?:rs\.?|inr|₹)\s*[\d,]+(?:\.\d{1,2})?|\b[\d,]+\s*(?:rupees|rs|inr|lakh|thousand)\b""", RegexOption.IGNORE_CASE)
    private val phoneRegex = Regex("""(?:\+?91[\s-]?)?\b[6-9]\d{9}\b""")
    private val upiRegex = Regex("""\b[a-zA-Z0-9._-]{2,64}@[a-zA-Z]{2,32}\b""")

    fun build(userDescription: String): FraudIncidentReport {
        val clean = userDescription.trim().take(2_500)
        val lower = clean.lowercase()

        val suspectedType = when {
            listOf("digital arrest", "police", "cbi", "parcel", "customs", "डिजिटल अरेस्ट", "गिरफ्तार").any { it in lower } ->
                "Digital-Arrest / Law-Enforcement Impersonation"
            listOf("upi", "qr", "collect", "gpay", "phonepe", "paytm", "यूपीआई").any { it in lower } ->
                "UPI / Payment Collect Fraud"
            listOf("kyc", "pan", "account block", "sim block", "केवाईसी", "खाता").any { it in lower } ->
                "Fake KYC / Banking Phishing"
            listOf("apk", "anydesk", "teamviewer", "screen share", "remote").any { it in lower } ->
                "Malicious APK / Remote-Access Takeover"
            listOf("otp", "pin", "cvv", "password", "ओटीपी", "पिन").any { it in lower } ->
                "OTP / Credential Compromise"
            listOf("job", "telegram", "task", "investment", "crypto", "trading").any { it in lower } ->
                "Job / Task / Investment Scam"
            listOf("electricity", "bill", "power", "bijli", "बिजली").any { it in lower } ->
                "Utility / Electricity Bill Disconnect Scam"
            else -> "General Suspected Cyber Fraud"
        }

        val amounts = amountRegex.findAll(clean).map { it.value.trim() }.distinct().take(5).toList()
        val phones = phoneRegex.findAll(clean).map { it.value.trim() }.distinct().take(5).toList()
        val upiIds = upiRegex.findAll(clean).map { it.value.trim() }
            .filterNot { it.contains("gmail.com", true) || it.contains("yahoo.com", true) || it.contains("outlook.com", true) }
            .distinct().take(5).toList()

        val timestamp = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

        val immediateSteps = buildList {
            add("Stop replying to the caller or sender immediately. Do NOT make any 'verification' transfer.")
            if (listOf("apk", "anydesk", "teamviewer", "screen", "remote").any { it in lower }) {
                add("Turn on Airplane Mode temporarily and uninstall any unknown .apk or remote-access apps.")
            }
            add("Call your bank's official helpline (from the back of your card) to freeze your card, UPI, or NetBanking.")
            add("Dial 1930 right away to register a cyber financial fraud alert and file details on cybercrime.gov.in.")
            add("Tell a trusted family member immediately so they can help you gather transaction screenshots calmly.")
        }

        val amountPhrase = amounts.firstOrNull() ?: "[exact amount]"
        val callScript = "Hello, I want to report a suspected $suspectedType involving $amountPhrase. " +
            "It happened on $timestamp. I have my bank/UPI transaction ID (UTR), scammer number/UPI ID, and screenshots ready."

        val checklist = listOf(
            "Bank / UPI Transaction ID (UTR or Reference Number)",
            "Exact date, time, and amount of every transaction",
            "Name of your bank / UPI app and last 4 digits of affected account or card",
            "Scammer's phone number, UPI ID, or website link",
            "Clear screenshots of SMS, WhatsApp chats, call logs, and payment receipts"
        )

        return FraudIncidentReport(
            generatedAtIso = timestamp,
            transcriptSummary = clean.ifBlank { "No incident description entered yet." },
            suspectedType = suspectedType,
            detectedAmounts = amounts,
            detectedPhones = phones,
            detectedUpiHandles = upiIds,
            immediateSteps = immediateSteps,
            callScriptFor1930 = callScript,
            evidenceChecklist = checklist
        )
    }
}
