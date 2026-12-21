package com.example.domain.usecase

import com.example.domain.model.AssessmentCategory
import com.example.domain.model.DetectedIndicator
import com.example.domain.model.IndicatorSeverity
import com.example.domain.model.IndicatorType
import com.example.domain.model.LinkInspectionResult
import java.net.URI

/**
 * Pure structural URL inspection tool.
 * Never fetches, opens, or executes the target URL, and explicitly states live website reputation is unavailable.
 */
object UrlTrustAnalyzer {

    private val shortenerDomains = setOf(
        "bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd", "buff.ly",
        "rb.gy", "cutt.ly", "shorturl.at", "tiny.cc", "rebrand.ly", "s.id", "lnkd.in"
    )

    private val suspiciousTlds = setOf(
        "xyz", "top", "tk", "ml", "ga", "cf", "gq", "click", "loan", "buzz",
        "work", "icu", "vip", "monster", "quest", "cfd", "sbs", "zip", "mov"
    )

    private val impersonatedBrands = mapOf(
        "sbi" to setOf("sbi.co.in", "onlinesbi.sbi", "sbicard.com"),
        "hdfc" to setOf("hdfcbank.com", "hdfc.com"),
        "icici" to setOf("icicibank.com"),
        "axis" to setOf("axisbank.com"),
        "paytm" to setOf("paytm.com"),
        "phonepe" to setOf("phonepe.com"),
        "npci" to setOf("npci.org.in"),
        "uidai" to setOf("uidai.gov.in"),
        "aadhaar" to setOf("uidai.gov.in"),
        "incometax" to setOf("incometax.gov.in"),
        "cybercrime" to setOf("cybercrime.gov.in"),
        "rbi" to setOf("rbi.org.in"),
        "amazon" to setOf("amazon.in", "amazon.com"),
        "flipkart" to setOf("flipkart.com"),
        "epfo" to setOf("epfindia.gov.in"),
        "indiapost" to setOf("indiapost.gov.in")
    )

    private val ipv4Regex = Regex("""^(\d{1,3}\.){3}\d{1,3}$""")
    private val ipv6Regex = Regex("""^\[?[0-9a-fA-F:]+\]?$""")

    fun inspect(rawUrl: String): LinkInspectionResult {
        val trimmed = rawUrl.trim()
        val liveNotice =
            "Structural inspection only: Live website reputation lookup is not connected. Even a link with no structural warning signs may still be unsafe."

        if (trimmed.startsWith("upi://", ignoreCase = true)) {
            return inspectUpiLink(rawUrl, trimmed, liveNotice)
        }

        if (trimmed.isBlank() || trimmed.length < 4 || !trimmed.contains(".")) {
            return LinkInspectionResult(
                originalInput = rawUrl,
                normalizedUrl = trimmed,
                scheme = "",
                host = "",
                registrableDomain = "",
                subdomains = emptyList(),
                usesHttps = false,
                category = AssessmentCategory.NOT_ENOUGH_TO_ASSESS,
                indicators = emptyList(),
                verifySteps = listOf("Paste a complete web address (for example, https://example.com) or a upi://pay link to inspect its structure."),
                avoidSteps = listOf("Do not tap unfamiliar links received from unknown senders."),
                liveReputationNotice = liveNotice
            )
        }

        val hasExplicitScheme = trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        val normalized = if (hasExplicitScheme) trimmed else "http://$trimmed"

        val uri = try {
            URI(normalized)
        } catch (_: Exception) {
            null
        }

        val scheme = (uri?.scheme ?: if (hasExplicitScheme) trimmed.substringBefore("://") else "unknown").lowercase()
        val host = (uri?.host ?: extractFallbackHost(normalized)).lowercase().trimEnd('.')
        val path = uri?.rawPath.orEmpty()
        val query = uri?.rawQuery.orEmpty()
        val usesHttps = scheme == "https"

        if (host.isBlank() || !host.contains(".")) {
            return LinkInspectionResult(
                originalInput = rawUrl,
                normalizedUrl = normalized,
                scheme = scheme,
                host = host,
                registrableDomain = host,
                subdomains = emptyList(),
                usesHttps = usesHttps,
                category = AssessmentCategory.NOT_ENOUGH_TO_ASSESS,
                indicators = emptyList(),
                verifySteps = listOf("Verify the full URL before opening it in any browser."),
                avoidSteps = listOf("Avoid malformed links containing hidden redirects or spaces."),
                liveReputationNotice = liveNotice
            )
        }

        val hostParts = host.split(".").filter { it.isNotBlank() }
        val registrableDomain = extractRegistrableDomain(hostParts)
        val domainPartsCount = registrableDomain.split(".").size
        val subdomains = if (hostParts.size > domainPartsCount) {
            hostParts.dropLast(domainPartsCount)
        } else {
            emptyList()
        }
        val tld = hostParts.lastOrNull().orEmpty()

        val indicators = mutableListOf<DetectedIndicator>()

        // 1. Non-HTTPS check
        if (!usesHttps) {
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.NON_HTTPS_URL,
                    title = if (hasExplicitScheme) "Unencrypted HTTP Link" else "No HTTPS Specified",
                    whySuspicious = "Legitimate banking, payment, and government websites use HTTPS encryption. Plain HTTP links do not encrypt data in transit.",
                    matchedExcerpt = scheme.ifBlank { "no https://" },
                    verifyStep = "Navigate directly to the organization's official HTTPS website by typing it yourself.",
                    avoidStep = "Never enter passwords, OTPs, or personal details on non-HTTPS links.",
                    severity = IndicatorSeverity.MEDIUM
                )
            )
        }

        // 2. IP-address-based URL
        if (ipv4Regex.matches(host) || (host.contains(":") && ipv6Regex.matches(host))) {
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.IP_ADDRESS_URL,
                    title = "Raw IP Address Instead of Domain Name",
                    whySuspicious = "Official banks and services use recognizable domain names, not raw numeric IP addresses.",
                    matchedExcerpt = host,
                    verifyStep = "Check the organization's verified domain name from an official statement or app.",
                    avoidStep = "Do not open raw IP address links sent via SMS or chat.",
                    severity = IndicatorSeverity.HIGH
                )
            )
        }

        // 3. Shortened URL warning
        if (registrableDomain in shortenerDomains || host in shortenerDomains) {
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.SHORTENED_URL,
                    title = "Shortened Link Hides True Destination",
                    whySuspicious = "URL shorteners conceal where the link actually leads, making it easy to disguise phishing or malware pages.",
                    matchedExcerpt = host,
                    verifyStep = "Ask the sender for the official full website name and type it manually into your browser.",
                    avoidStep = "Do not tap shortened links in financial, delivery, KYC, or prize messages.",
                    severity = IndicatorSeverity.HIGH
                )
            )
        }

        // 4. Unusual characters (@ credential trick, punycode xn--, non-ASCII homoglyphs, excessive hyphens)
        val hasAtTrick = trimmed.substringBefore("?").contains("@")
        val hasPunycode = host.contains("xn--")
        val hasNonAscii = trimmed.any { it.code > 127 }
        val excessiveHyphens = host.count { it == '-' } >= 3
        if (hasAtTrick || hasPunycode || hasNonAscii || excessiveHyphens) {
            val reasons = buildList {
                if (hasAtTrick) add("contains '@' which can disguise the real destination")
                if (hasPunycode) add("uses punycode (xn--) often used in lookalike domains")
                if (hasNonAscii) add("contains non-standard characters that mimic Latin letters")
                if (excessiveHyphens) add("uses many hyphens typical of fake portals")
            }
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.UNUSUAL_URL_CHARS,
                    title = "Unusual Characters or Obfuscated Structure",
                    whySuspicious = "This link ${reasons.joinToString("; ")}.",
                    matchedExcerpt = host,
                    verifyStep = "Read the actual domain immediately before the first '/' very carefully.",
                    avoidStep = "Do not open obfuscated or lookalike URLs.",
                    severity = IndicatorSeverity.HIGH
                )
            )
        }

        // 5. Lookalike brand impersonation check using domain-label / boundary matching
        // Avoids false positives like "thisbigstore.com" matching "sbi" or "orbit.com" matching "rbi".
        for ((brand, officialDomains) in impersonatedBrands) {
            val hostLabelRegex = Regex(
                """(^|[.-])${Regex.escape(brand)}([.-]|$|kyc|bank|login|verify|update|secure|pay|card|online|help|support)""",
                RegexOption.IGNORE_CASE
            )
            val pathSegmentRegex = Regex("""(^|[./_-])${Regex.escape(brand)}([./_-]|$)""", RegexOption.IGNORE_CASE)
            val mentionsBrand = hostLabelRegex.containsMatchIn(host) || pathSegmentRegex.containsMatchIn(path.lowercase())
            val isOfficial = officialDomains.any { official ->
                host == official || host.endsWith(".$official")
            }
            if (mentionsBrand && !isOfficial) {
                indicators.add(
                    DetectedIndicator(
                        type = IndicatorType.LOOKALIKE_DOMAIN,
                        title = "Possible Lookalike Domain (${brand.uppercase()})",
                        whySuspicious = "The link references '$brand', but the real domain is '$registrableDomain' rather than an official ${brand.uppercase()} domain (${officialDomains.joinToString()}).",
                        matchedExcerpt = host,
                        verifyStep = "Open the official ${brand.uppercase()} app or type ${officialDomains.first()} manually.",
                        avoidStep = "Never log in or enter KYC/OTP details on unofficial lookalike domains.",
                        severity = IndicatorSeverity.HIGH
                    )
                )
                break
            }
        }

        // 6. Suspicious subdomains (deep nesting or credential/kyc keywords in subdomain)
        val suspiciousSubKeywords = listOf("kyc", "verify", "update", "secure", "login", "refund", "support", "bank", "upi", "pay")
        val flaggedSub = subdomains.firstOrNull { sub -> suspiciousSubKeywords.any { sub.contains(it) } }
        if (subdomains.size >= 3 || flaggedSub != null) {
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.SUSPICIOUS_SUBDOMAIN,
                    title = "Suspicious Subdomain Structure",
                    whySuspicious = "Scammers place reassuring words like '${flaggedSub ?: subdomains.joinToString(".")}' before a completely different main domain ('$registrableDomain').",
                    matchedExcerpt = subdomains.joinToString("."),
                    verifyStep = "Focus on the main registrable domain ('$registrableDomain'), not the words at the start of the link.",
                    avoidStep = "Do not assume words like 'secure' or 'verify' at the start of a link mean it is official.",
                    severity = IndicatorSeverity.MEDIUM
                )
            )
        }

        // 7. Suspicious TLD or direct APK/executable download
        if (tld in suspiciousTlds) {
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.SUSPICIOUS_TLD,
                    title = "Uncommon High-Risk Domain Extension (.$tld)",
                    whySuspicious = "Low-cost extensions like .$tld are frequently abused for short-lived phishing websites.",
                    matchedExcerpt = ".$tld",
                    verifyStep = "Official Indian banks and government portals typically use .co.in, .com, .org.in, or .gov.in.",
                    avoidStep = "Do not submit banking or identity information on unfamiliar .$tld sites.",
                    severity = IndicatorSeverity.MEDIUM
                )
            )
        }

        if (path.lowercase().endsWith(".apk") || query.lowercase().contains(".apk")) {
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.APK_INSTALL_REQUEST,
                    title = "Direct Android APK Download Link",
                    whySuspicious = "This link points directly to an Android installation package (.apk) outside Google Play.",
                    matchedExcerpt = path.ifBlank { query },
                    verifyStep = "Install apps only from official app stores after checking the developer name.",
                    avoidStep = "Do not download or install .apk files from links.",
                    severity = IndicatorSeverity.HIGH
                )
            )
        }

        val highCount = indicators.count { it.severity == IndicatorSeverity.HIGH }
        val totalWeight = indicators.sumOf { it.severity.weight }
        val category = when {
            highCount >= 2 || totalWeight >= 5 -> AssessmentCategory.STRONG_WARNING_SIGNS
            indicators.isNotEmpty() -> AssessmentCategory.PAUSE_AND_VERIFY
            else -> AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS
        }

        return LinkInspectionResult(
            originalInput = rawUrl,
            normalizedUrl = normalized,
            scheme = scheme,
            host = host,
            registrableDomain = registrableDomain,
            subdomains = subdomains,
            usesHttps = usesHttps,
            category = category,
            indicators = indicators.sortedByDescending { it.severity.weight },
            verifySteps = indicators.map { it.verifyStep }.distinct().ifEmpty {
                listOf(
                    "Confirm that '$registrableDomain' matches the official website before visiting.",
                    "Type the official website directly in your browser rather than following message links."
                )
            },
            avoidSteps = indicators.map { it.avoidStep }.distinct().ifEmpty {
                listOf(
                    "Do not enter OTPs, UPI PINs, or passwords on pages opened from unexpected messages."
                )
            },
            liveReputationNotice = liveNotice
        )
    }

    private fun inspectUpiLink(rawUrl: String, trimmed: String, liveNotice: String): LinkInspectionResult {
        val query = trimmed.substringAfter("?", missingDelimiterValue = "")
        val params = query.split("&").mapNotNull { part ->
            val key = part.substringBefore("=").lowercase()
            val value = runCatching {
                java.net.URLDecoder.decode(part.substringAfter("=", ""), "UTF-8")
            }.getOrDefault(part.substringAfter("=", ""))
            if (key.isNotBlank()) key to value else null
        }.toMap()

        val payeeAddress = params["pa"].orEmpty().trim()
        val payeeName = params["pn"].orEmpty().trim()
        val amount = params["am"].orEmpty().trim()
        val note = params["tn"].orEmpty().trim()

        val indicators = mutableListOf(
            DetectedIndicator(
                type = IndicatorType.URGENT_PAYMENT,
                title = "UPI Payment Intent Link (Sends Money Out)",
                whySuspicious = "Opening a upi://pay link initiates sending money FROM your account. Remember: you NEVER need to enter your UPI PIN or approve a payment link to receive money or a refund.",
                matchedExcerpt = buildString {
                    if (payeeAddress.isNotBlank()) append("Payee: $payeeAddress")
                    if (amount.isNotBlank()) append(if (isNotEmpty()) " • Amount: ₹$amount" else "Amount: ₹$amount")
                    if (payeeName.isNotBlank()) append(if (isNotEmpty()) " • Name: $payeeName" else "Name: $payeeName")
                }.ifBlank { "upi://pay link" },
                verifyStep = "Only proceed if you personally owe this verified person or merchant. Confirm the payee name inside your bank app.",
                avoidStep = "Never enter your UPI PIN if a caller or message says it will 'credit' or 'refund' money to you.",
                severity = if (amount.isNotBlank() || note.contains("refund", true) || note.contains("prize", true)) {
                    IndicatorSeverity.HIGH
                } else {
                    IndicatorSeverity.MEDIUM
                }
            )
        )

        val category = if (indicators.any { it.severity == IndicatorSeverity.HIGH }) {
            AssessmentCategory.STRONG_WARNING_SIGNS
        } else {
            AssessmentCategory.PAUSE_AND_VERIFY
        }

        return LinkInspectionResult(
            originalInput = rawUrl,
            normalizedUrl = trimmed,
            scheme = "upi",
            host = payeeAddress.ifBlank { "upi-intent" },
            registrableDomain = payeeAddress.substringAfter("@", "upi"),
            subdomains = emptyList(),
            usesHttps = false,
            category = category,
            indicators = indicators,
            verifySteps = listOf(
                "Verify the payee VPA (${payeeAddress.ifBlank { "unknown" }}) directly with the recipient by phone.",
                "Remember: receiving money via UPI never requires approving a payment link or entering your PIN."
            ),
            avoidSteps = listOf(
                "Do not tap unexpected upi://pay links sent for 'refunds', 'cashback', 'KYC', or 'prizes'."
            ),
            liveReputationNotice = liveNotice
        )
    }

    private fun extractFallbackHost(normalizedUrl: String): String {
        val afterScheme = normalizedUrl.substringAfter("://")
        val beforePath = afterScheme.substringBefore("/").substringBefore("?").substringBefore("#")
        return beforePath.substringAfterLast("@").substringBefore(":")
    }

    private fun extractRegistrableDomain(parts: List<String>): String {
        if (parts.size <= 2) return parts.joinToString(".")
        val secondLevelIndicators = setOf("co", "org", "gov", "nic", "ac", "edu", "net", "res")
        val secondLast = parts[parts.size - 2]
        val last = parts.last()
        return if (last.length == 2 && secondLast in secondLevelIndicators && parts.size >= 3) {
            parts.takeLast(3).joinToString(".")
        } else {
            parts.takeLast(2).joinToString(".")
        }
    }
}
