package com.example.domain.usecase

import com.example.domain.model.AssessmentCategory
import com.example.domain.model.DetectedIndicator
import com.example.domain.model.IndicatorSeverity
import com.example.domain.model.IndicatorType
import com.example.domain.model.MessageAssessment
import com.example.domain.model.ScanSourceType

data class SampleMessage(
    val id: String,
    val label: String,
    val text: String
)

/**
 * Fully offline, explainable deterministic scam pattern detector.
 * Never guarantees a message is genuine or safe.
 */
object DeterministicScamDetector {

    private const val MAX_INPUT_CHARS = 8_000
    private const val MIN_ASSESSABLE_CHARS = 12

    val demoSamples: List<SampleMessage> = listOf(
        SampleMessage(
            id = "sample_kyc_bank",
            label = "Fake Bank KYC Block",
            text = "URGENT: Your SBI YONO account will be blocked within 2 hours because your PAN KYC expired. Update immediately at http://sbi-kyc-update.xyz/verify or share the 6-digit OTP sent to your phone."
        ),
        SampleMessage(
            id = "sample_digital_arrest",
            label = "Digital Arrest Threat",
            text = "FINAL NOTICE from Mumbai Cyber Police & CBI. A parcel in your Aadhaar name was seized. You are under digital arrest. Keep this strictly confidential, do not inform family, and join WhatsApp video call now to pay clearance deposit."
        ),
        SampleMessage(
            id = "sample_apk_screen",
            label = "APK & Screen Share Request",
            text = "Dear customer, your electricity bill payment failed and power will be disconnected tonight. Download ElectricitySupport.apk and install AnyDesk so our officer can verify your UPI PIN for refund."
        ),
        SampleMessage(
            id = "sample_lottery",
            label = "Prize / Lottery Claim",
            text = "Congratulations! You won Rs 25,00,000 in KBC WhatsApp Lucky Draw! Pay Rs 4,999 processing fee via UPI today to release your reward. Contact officer on personal WhatsApp immediately."
        ),
        SampleMessage(
            id = "sample_neutral",
            label = "Ordinary Reminder (No Obvious Signs)",
            text = "Hi, let's meet for dinner at 8 PM on Saturday near the community park. Let me know if that works for everyone."
        )
    )

    private data class DetectionRule(
        val type: IndicatorType,
        val title: String,
        val whySuspicious: String,
        val verifyStep: String,
        val avoidStep: String,
        val severity: IndicatorSeverity,
        val pattern: Regex
    )

    private val rules: List<DetectionRule> = listOf(
        DetectionRule(
            type = IndicatorType.OTP_OR_PIN_REQUEST,
            title = "OTP, UPI PIN, or Password Request",
            whySuspicious = "Banks, UPI apps, and government agencies never ask you to read out or send an OTP, UPI PIN, ATM PIN, CVV, or password to receive money or complete KYC.",
            verifyStep = "Open your bank or UPI app directly (not via a link) to see if any real notification exists.",
            avoidStep = "Never share an OTP, UPI PIN, MPIN, CVV, or password with anyone — even if they claim to be bank staff.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(otp|upi\s*pin|mpin|atm\s*pin|cvv|passcode|password|verification\s*code|6[\s-]?digit\s*code|enter\s*pin\s*to\s*receive)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.APK_INSTALL_REQUEST,
            title = "APK or Unverified App Installation",
            whySuspicious = "Scammers send .apk files over WhatsApp or SMS to install spyware that silently reads SMS OTPs and banking notifications.",
            verifyStep = "Check the official Google Play Store listing directly if you genuinely need a service's app.",
            avoidStep = "Do not download or install any .apk file sent via chat, SMS, or an unknown website.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """(\.apk\b|install\s+the\s+attached\s+app|download\s+support\s+app|unknown\s+sources|sideload)""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.REMOTE_ACCESS_APP,
            title = "Remote-Access or Screen-Sharing Request",
            whySuspicious = "Remote-control apps let an outsider view your screen, see OTPs arrive, and operate your banking apps remotely.",
            verifyStep = "End the conversation and call your service provider using the number printed on your card or official website.",
            avoidStep = "Never install AnyDesk, TeamViewer, QuickSupport, RustDesk, or share your screen with an unknown caller.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(anydesk|teamviewer|quicksupport|rustdesk|ammyy|screen\s*shar(e|ing)|remote\s*(access|support|control))\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.THREAT_OR_INTIMIDATION,
            title = "Threats, Arrest, or Intimidation",
            whySuspicious = "Fraudsters use fear — such as 'digital arrest', police warrants, court cases, or immediate disconnection — to stop you from thinking calmly or asking family.",
            verifyStep = "Pause and speak to a trusted family member. Genuine police or courts do not conduct 'digital arrest' over video calls.",
            avoidStep = "Do not stay on a threatening video call or transfer money to 'clear' a legal case.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(digital\s*arrest|arrest\s*warrant|cbi|enforcement\s*directorate|narcotics|cyber\s*police|legal\s*action|disconnected\s*tonight|power\s*will\s*be\s*cut|police\s*case|fir\s*registered|seized\s*parcel)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.FAKE_KYC_OR_ACCOUNT_BLOCK,
            title = "Fake KYC or Account-Blocking Pressure",
            whySuspicious = "Threatening that a bank account, SIM card, or wallet will be blocked unless KYC is updated via a link is one of India's most common phishing tactics.",
            verifyStep = "Check your KYC status inside your official bank app or visit your nearest bank branch.",
            avoidStep = "Do not tap KYC update links inside SMS or WhatsApp messages.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(kyc\s*(expired|pending|suspended|update|verify)|account\s*(will\s*be\s*)?(blocked|suspended|frozen|deactivated)|pan\s*(kyc|update)|sim\s*(will\s*be\s*)?blocked)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.URGENT_PAYMENT,
            title = "Urgent Payment or Advance-Fee Request",
            whySuspicious = "Requests to pay a processing fee, clearance deposit, customs charge, or urgent UPI transfer are strong indicators of financial fraud.",
            verifyStep = "Verify any payment request through an independent, trusted channel — never the number inside the message.",
            avoidStep = "Never pay a fee to claim a refund, prize, job offer, or to avoid a supposed arrest.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(processing\s*fee|clearance\s*(fee|deposit)|registration\s*fee|pay\s*now|send\s*money|transfer\s*immediately|upi\s*collect|scan\s*qr\s*to\s*receive|refund\s*qr|customs\s*duty|deposit\s*rs\.?\s*\d+)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.SECRECY_PRESSURE,
            title = "Unusual Secrecy Request",
            whySuspicious = "Scammers tell victims not to tell family or friends so nobody can point out the warning signs.",
            verifyStep = "Talk immediately with a trusted family member or friend before taking any action.",
            avoidStep = "Never obey a stranger asking you to keep a financial or legal matter secret.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(keep\s*(this\s*)?(strictly\s*)?(secret|confidential)|do\s*not\s*(tell|inform)\s*(anyone|family|friends|police)|don't\s*tell\s*anyone|strictly\s*confidential)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.PRIZE_OR_LOTTERY,
            title = "Unexpected Prize, Lottery, or Reward Claim",
            whySuspicious = "Unsolicited messages claiming you won a lottery, cashback, or lucky draw are designed to lure you into paying fees or entering credentials.",
            verifyStep = "Remember: legitimate prizes do not require advance payments, UPI PIN entry, or personal banking details.",
            avoidStep = "Do not click claim links or pay taxes/fees to unlock an unexpected prize.",
            severity = IndicatorSeverity.MEDIUM,
            pattern = Regex(
                """\b(congratulations|lucky\s*draw|you\s*(have\s*)?won|lottery|kbc\s*winner|jackpot|claim\s*(your\s*)?(prize|reward|bonus|cashback)|free\s*gift)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.AUTHORITY_IMPERSONATION,
            title = "Possible Impersonation of Bank, Government, or Brand",
            whySuspicious = "Fraudsters borrow trusted names like RBI, Income Tax, SBI, HDFC, TRAI, FedEx, or Amazon to appear legitimate.",
            verifyStep = "Contact the organization only using the phone number on your official card, statement, or government .gov.in portal.",
            avoidStep = "Do not trust a sender simply because the message mentions a well-known bank or government department.",
            severity = IndicatorSeverity.MEDIUM,
            pattern = Regex(
                """\b(rbi|reserve\s*bank|income\s*tax|trai|sbi|yono|hdfc|icici|axis\s*bank|paytm|phonepe|gpay|epfo|aadhaar|uidai|india\s*post|fedex|dhl|customs\s*department)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.UNOFFICIAL_CHANNEL_SHIFT,
            title = "Push to Unofficial Messaging Channels",
            whySuspicious = "Moving a conversation to personal WhatsApp or Telegram helps scammers evade official monitoring and scam filters.",
            verifyStep = "Keep banking, job, and shopping conversations inside the official app or verified customer-care channels.",
            avoidStep = "Avoid moving official financial or support discussions to personal WhatsApp or Telegram accounts.",
            severity = IndicatorSeverity.MEDIUM,
            pattern = Regex(
                """\b(whatsapp\s*(video\s*call|me|now|officer|number)|telegram\s*(group|channel|id|manager)|contact\s*on\s*personal|dm\s*for\s*task)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.SENSITIVE_INFO_REQUEST,
            title = "Request for Sensitive Personal or Financial Details",
            whySuspicious = "Sharing Aadhaar, PAN, card numbers, expiry dates, or bank account credentials over chat can lead to identity theft or unauthorized transactions.",
            verifyStep = "Verify why the information is needed using an official channel before submitting any document.",
            avoidStep = "Do not send photos of your card, Aadhaar, PAN, or banking logins in response to unsolicited messages.",
            severity = IndicatorSeverity.MEDIUM,
            pattern = Regex(
                """\b(card\s*number|expiry\s*date|bank\s*details|account\s*number|share\s*(your\s*)?(aadhaar|pan|debit\s*card|credit\s*card)|net\s*banking\s*id)\b""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.URGENCY_PRESSURE,
            title = "High-Urgency Time Pressure",
            whySuspicious = "Artificial deadlines like 'within 2 hours', 'today only', or 'immediate action' are used to rush you into acting without checking.",
            verifyStep = "Take a five-minute pause. Real institutions give clear written notice and official appeal options.",
            avoidStep = "Do not rush into clicking links or approving transactions because of an alarming countdown.",
            severity = IndicatorSeverity.LOW,
            pattern = Regex(
                """\b(urgent|immediately|within\s*\d+\s*(min|minute|hour|hr)s?|act\s*now|final\s*(notice|warning)|last\s*chance|expires?\s*today|right\s*now|turant|abhi|aaj\s*hi)\b|(तुरंत|अभी|आज\s*ही|अंतिम\s*चेतावनी|तातडीने|लगेच)""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.OTP_OR_PIN_REQUEST,
            title = "OTP / PIN Request (Hindi / Hinglish / Marathi)",
            whySuspicious = "Genuine banks, UPI apps, and officials never ask for your OTP or PIN in Hindi, Marathi, Hinglish, or English.",
            verifyStep = "Check your official bank or UPI app directly before taking any action.",
            avoidStep = "Never read out or forward an OTP or UPI PIN to anyone.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(otp\s*batao|otp\s*bhejo|otp\s*share|pin\s*daalo|pin\s*batao|pin\s*bhejo)\b|(ओटीपी|यूपीआई\s*पिन|पिन\s*सांगा|पिन\s*बताएं|ओटीपी\s*पाठवा|ओटीपी\s*भेजें)""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.FAKE_KYC_OR_ACCOUNT_BLOCK,
            title = "Account Block, KYC, or Electricity Bill Threat (Regional)",
            whySuspicious = "Threats like 'khata band', 'bijli bill', or 'खाता बंद' try to scare you into clicking fake update links or downloading spyware apps.",
            verifyStep = "Verify your account or electricity bill inside the official utility or bank app.",
            avoidStep = "Do not open links or install apps sent in warning messages about blocked accounts or disconnected power.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(khata\s*band|account\s*band|bijli\s*(bill|kat|cut)|kyc\s*karo|kyc\s*karva|sim\s*band|number\s*band)\b|(खाता\s*बंद|केवाईसी|बिजली\s*बिल|बीज\s*बिल|लाईट\s*बिल|वीज\s*बिल|सिम\s*बंद|खाते\s*बंद)""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.THREAT_OR_INTIMIDATION,
            title = "Arrest or Police Threat (Regional)",
            whySuspicious = "Messages threatening arrest ('गिरफ्तार' / 'डिजिटल अरेस्ट' / 'अटक') over phone or video call are classic intimidation scams.",
            verifyStep = "Disconnect calmly and speak with a trusted family member or call 1930 if worried.",
            avoidStep = "Do not stay on threatening calls or transfer money to avoid supposed arrest.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(giraftar|police\s*case\s*darj|parcel\s*pakda|kanooni\s*karvai)\b|(डिजिटल\s*अरेस्ट|गिरफ्तार|अटक|पोलिस\s*कारवाई|पुलिस\s*केस|कानूनी\s*कार्रवाई|जप्त)""",
                RegexOption.IGNORE_CASE
            )
        ),
        DetectionRule(
            type = IndicatorType.URGENT_PAYMENT,
            title = "Payment or Lottery Fee Demand (Regional)",
            whySuspicious = "Asking you to send money ('paise bhejo', 'पैसे भेजें', 'लॉटरी') to unlock a prize, job, or refund is a strong fraud sign.",
            verifyStep = "Pause and double-check independently with family or your bank.",
            avoidStep = "Never pay fees or scan QR codes to receive money.",
            severity = IndicatorSeverity.HIGH,
            pattern = Regex(
                """\b(paise\s*bhejo|paisa\s*bhejo|lottery\s*jeeta|inaam\s*jeeta|fees\s*jama)\b|(पैसे\s*भेजें|पैसे\s*पाठवा|लॉटरी|इनाम\s*जीता|बक्षीस|शुल्क\s*भरा)""",
                RegexOption.IGNORE_CASE
            )
        )
    )

    private val urlPattern = Regex("""(upi://pay[^\s<>"]*|https?://[^\s<>"]+|www\.[^\s<>"]+|\b[a-zA-Z0-9-]+\.(xyz|top|tk|ml|ga|cf|gq|click|loan|buzz|work|shop|icu|vip|in|com|co|org|net)(/[^\s<>"]*)?)""", RegexOption.IGNORE_CASE)

    fun analyze(
        rawInput: String,
        sourceType: ScanSourceType = ScanSourceType.MESSAGE
    ): MessageAssessment {
        val cleaned = rawInput.trim().take(MAX_INPUT_CHARS)

        if (cleaned.length < MIN_ASSESSABLE_CHARS || cleaned.split(Regex("\\s+")).size < 2 && !urlPattern.containsMatchIn(cleaned)) {
            return MessageAssessment(
                sourceType = sourceType,
                category = AssessmentCategory.NOT_ENOUGH_TO_ASSESS,
                summary = "There is too little text to perform a meaningful assessment. Paste the full message or inspect any web links directly.",
                indicators = emptyList(),
                verifySteps = listOf(
                    "Paste the complete message including any sender context or link.",
                    "If you received a short link only, use the Digital Trust Scanner."
                ),
                avoidSteps = listOf(
                    "Do not reply or tap unfamiliar links before verifying the sender."
                ),
                limitations = "Short fragments cannot be reliably evaluated. Automated checks never guarantee a message is genuine."
            )
        }

        val indicators = mutableListOf<DetectedIndicator>()

        for (rule in rules) {
            val match = rule.pattern.find(cleaned)
            if (match != null) {
                indicators.add(
                    DetectedIndicator(
                        type = rule.type,
                        title = rule.title,
                        whySuspicious = rule.whySuspicious,
                        matchedExcerpt = extractExcerpt(cleaned, match.range),
                        verifyStep = rule.verifyStep,
                        avoidStep = rule.avoidStep,
                        severity = rule.severity
                    )
                )
            }
        }

        // Inspect embedded URLs via UrlTrustAnalyzer
        val urlMatches = urlPattern.findAll(cleaned).map { it.value }.distinct().take(3).toList()
        if (urlMatches.isNotEmpty()) {
            val worstUrlResult = urlMatches
                .map { UrlTrustAnalyzer.inspect(it) }
                .maxByOrNull { it.indicators.sumOf { ind -> ind.severity.weight } }
            val hasLinkFlags = worstUrlResult != null && worstUrlResult.indicators.isNotEmpty()
            indicators.add(
                DetectedIndicator(
                    type = IndicatorType.SUSPICIOUS_LINK,
                    title = if (hasLinkFlags) "Suspicious Link Detected" else "Link Present in Message",
                    whySuspicious = if (hasLinkFlags) {
                        "This message contains a link with structural warning signs (${worstUrlResult?.indicators?.joinToString { it.title }})."
                    } else {
                        "Unsolicited links in SMS or WhatsApp messages can lead to phishing pages designed to look like real banks or services."
                    },
                    matchedExcerpt = urlMatches.first(),
                    verifyStep = "Inspect the link in Kavach's Digital Trust Scanner and navigate to the official website manually instead of tapping the link.",
                    avoidStep = "Do not tap embedded links or enter passwords, OTPs, or payment details on linked pages.",
                    severity = if (hasLinkFlags) IndicatorSeverity.HIGH else IndicatorSeverity.MEDIUM
                )
            )
        }

        val highCount = indicators.count { it.severity == IndicatorSeverity.HIGH }
        val totalWeight = indicators.sumOf { it.severity.weight }

        val category = when {
            highCount >= 2 || totalWeight >= 6 -> AssessmentCategory.STRONG_WARNING_SIGNS
            indicators.isNotEmpty() -> AssessmentCategory.PAUSE_AND_VERIFY
            else -> AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS
        }

        val summary = when (category) {
            AssessmentCategory.STRONG_WARNING_SIGNS ->
                "Multiple strong fraud warning signs were detected (${indicators.size} indicators). Treat this request with high caution."
            AssessmentCategory.PAUSE_AND_VERIFY ->
                "Some warning patterns were found (${indicators.size} indicator${if (indicators.size == 1) "" else "s"}). Pause and verify independently before acting."
            AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS ->
                "No obvious scam patterns matched Kavach's local rules. This does NOT prove the message is genuine or safe—always stay cautious with money and personal data."
            AssessmentCategory.NOT_ENOUGH_TO_ASSESS ->
                "Not enough information to assess."
        }

        val verifySteps = indicators.map { it.verifyStep }.distinct().ifEmpty {
            listOf(
                "Confirm the sender's identity through a trusted phone number or official app.",
                "Pause and ask a trusted family member if anything feels unusual."
            )
        }

        val avoidSteps = indicators.map { it.avoidStep }.distinct().ifEmpty {
            listOf(
                "Never share OTPs, UPI PINs, or passwords even if a message appears ordinary.",
                "Do not act under sudden financial pressure."
            )
        }

        return MessageAssessment(
            sourceType = sourceType,
            category = category,
            summary = summary,
            indicators = indicators.sortedByDescending { it.severity.weight },
            verifySteps = verifySteps,
            avoidSteps = avoidSteps,
            limitations = "Local rule analysis checks common fraud patterns on your device without uploading the message. Scammers frequently invent new wording, so absence of warnings never guarantees safety."
        )
    }

    private fun extractExcerpt(text: String, range: IntRange): String {
        val start = (range.first - 20).coerceAtLeast(0)
        val end = (range.last + 21).coerceAtMost(text.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < text.length) "…" else ""
        return "$prefix${text.substring(start, end).replace("\n", " ").trim()}$suffix"
    }
}
