package com.example

import com.example.core.i18n.AppLanguage
import com.example.core.i18n.stringsFor
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.IndicatorType
import com.example.domain.usecase.AcademyCatalog
import com.example.domain.usecase.AiOutputValidator
import com.example.domain.usecase.DeterministicScamDetector
import com.example.domain.usecase.UrlTrustAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KavachUnitTests {

    @Test
    fun deterministicDetector_flagsStrongWarningOnKycOtpAndLink() {
        val sample = "URGENT: Your bank account will be blocked today. Update KYC at http://sbi-kyc.xyz and share your 6-digit OTP immediately."
        val result = DeterministicScamDetector.analyze(sample)

        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, result.category)
        val types = result.indicators.map { it.type }.toSet()
        assertTrue(types.contains(IndicatorType.OTP_OR_PIN_REQUEST))
        assertTrue(types.contains(IndicatorType.FAKE_KYC_OR_ACCOUNT_BLOCK))
        assertTrue(types.contains(IndicatorType.SUSPICIOUS_LINK))
        assertTrue(result.verifySteps.isNotEmpty())
        assertTrue(result.avoidSteps.isNotEmpty())
    }

    @Test
    fun deterministicDetector_flagsDigitalArrestAndSecrecy() {
        val sample = "Cyber Crime Police notice: You are under digital arrest. Stay on video call, do not tell family, and transfer Rs 50,000 for verification."
        val result = DeterministicScamDetector.analyze(sample)

        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, result.category)
        val types = result.indicators.map { it.type }.toSet()
        assertTrue(types.contains(IndicatorType.THREAT_OR_INTIMIDATION) || types.contains(IndicatorType.AUTHORITY_IMPERSONATION))
        assertTrue(types.contains(IndicatorType.SECRECY_PRESSURE))
    }

    @Test
    fun deterministicDetector_flagsApkAndRemoteAccess() {
        val sample = "Download ElectricityBill.apk and install AnyDesk so our agent can assist."
        val result = DeterministicScamDetector.analyze(sample)

        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, result.category)
        val types = result.indicators.map { it.type }.toSet()
        assertTrue(types.contains(IndicatorType.APK_INSTALL_REQUEST))
        assertTrue(types.contains(IndicatorType.REMOTE_ACCESS_APP))
    }

    @Test
    fun deterministicDetector_benignMessageReturnsNoObviousSignsWithoutGuarantee() {
        val sample = "Hi mom, I reached the office safely. Let's have dinner together at 8 PM tonight."
        val result = DeterministicScamDetector.analyze(sample)

        assertEquals(AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS, result.category)
        assertTrue(result.indicators.isEmpty())
        assertFalse(result.summary.contains("100% safe", ignoreCase = true))
        assertTrue(result.limitations.contains("never guarantees safety", ignoreCase = true))
    }

    @Test
    fun deterministicDetector_shortInputReturnsNotEnoughToAssess() {
        val result = DeterministicScamDetector.analyze("Ok")
        assertEquals(AssessmentCategory.NOT_ENOUGH_TO_ASSESS, result.category)
    }

    @Test
    fun urlTrustAnalyzer_flagsInsecureLookalikeSuspiciousTld() {
        val res = UrlTrustAnalyzer.inspect("http://sbi-kyc.verify-portal.xyz/login")
        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, res.category)
        assertFalse(res.usesHttps)
        assertEquals("verify-portal.xyz", res.registrableDomain)
        val types = res.indicators.map { it.type }.toSet()
        assertTrue(types.contains(IndicatorType.NON_HTTPS_URL))
        assertTrue(types.contains(IndicatorType.LOOKALIKE_DOMAIN))
        assertTrue(types.contains(IndicatorType.SUSPICIOUS_TLD))
        assertTrue(res.liveReputationNotice.contains("reputation", ignoreCase = true))
    }

    @Test
    fun urlTrustAnalyzer_flagsShortenedUrl() {
        val res = UrlTrustAnalyzer.inspect("https://bit.ly/3xyz99")
        assertTrue(
            res.category == AssessmentCategory.PAUSE_AND_VERIFY ||
                res.category == AssessmentCategory.STRONG_WARNING_SIGNS
        )
        assertTrue(res.indicators.any { it.type == IndicatorType.SHORTENED_URL })
    }

    @Test
    fun urlTrustAnalyzer_blankInputReturnsNotEnoughToAssess() {
        val res = UrlTrustAnalyzer.inspect("   ")
        assertEquals(AssessmentCategory.NOT_ENOUGH_TO_ASSESS, res.category)
    }

    @Test
    fun aiOutputValidator_categoryFloorNeverDowngradesStrongWarning() {
        assertEquals(
            AssessmentCategory.STRONG_WARNING_SIGNS,
            AiOutputValidator.enforceCategoryFloor(
                aiCategory = AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS,
                deterministicCategory = AssessmentCategory.STRONG_WARNING_SIGNS
            )
        )
        assertEquals(
            AssessmentCategory.PAUSE_AND_VERIFY,
            AiOutputValidator.enforceCategoryFloor(
                aiCategory = AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS,
                deterministicCategory = AssessmentCategory.PAUSE_AND_VERIFY
            )
        )
    }

    @Test
    fun academyCatalog_containsAllTwelveUniqueModulesWithValidQuizzes() {
        val modules = AcademyCatalog.modules
        assertEquals(12, modules.size)
        assertEquals(12, modules.map { it.id }.toSet().size)
        modules.forEachIndexed { idx, mod ->
            assertEquals(idx + 1, mod.number)
            assertTrue(mod.quiz.isNotEmpty())
            mod.quiz.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices)
            }
        }
    }

    @Test
    fun localization_supportsEnglishHindiAndMarathiDistinctly() {
        val en = stringsFor(AppLanguage.ENGLISH)
        val hi = stringsFor(AppLanguage.HINDI)
        val mr = stringsFor(AppLanguage.MARATHI)

        assertNotEquals(en.tagline, hi.tagline)
        assertNotEquals(en.tagline, mr.tagline)
        assertNotEquals(hi.tagline, mr.tagline)
        assertTrue(AppLanguage.HINDI.usesDevanagari)
        assertTrue(AppLanguage.MARATHI.usesDevanagari)
        assertFalse(AppLanguage.ENGLISH.usesDevanagari)
    }

    @Test
    fun deterministicDetector_flagsHinglishAndDevanagariScamPatterns() {
        val hinglish = DeterministicScamDetector.analyze(
            "Aapka khata band ho jayega, bijli bill turant bharo aur apna otp batao."
        )
        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, hinglish.category)
        assertTrue(hinglish.indicators.any { it.type == IndicatorType.OTP_OR_PIN_REQUEST })
        assertTrue(hinglish.indicators.any { it.type == IndicatorType.FAKE_KYC_OR_ACCOUNT_BLOCK })

        val devanagari = DeterministicScamDetector.analyze(
            "आपका खाता बंद होने वाला है, तुरंत ओटीपी भेजें या डिजिटल अरेस्ट किया जाएगा।"
        )
        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, devanagari.category)
        assertTrue(devanagari.indicators.any { it.type == IndicatorType.THREAT_OR_INTIMIDATION })
    }

    @Test
    fun urlTrustAnalyzer_avoidsSubstringFalsePositivesAndFlagsUpiPay() {
        val storeRes = UrlTrustAnalyzer.inspect("https://thisbigstore.com/products")
        assertFalse(storeRes.indicators.any { it.type == IndicatorType.LOOKALIKE_DOMAIN })

        val orbitRes = UrlTrustAnalyzer.inspect("https://orbit.com/home")
        assertFalse(orbitRes.indicators.any { it.type == IndicatorType.LOOKALIKE_DOMAIN })

        val sbiLookalike = UrlTrustAnalyzer.inspect("https://sbi-kyc-alert.xyz/login")
        assertTrue(sbiLookalike.indicators.any { it.type == IndicatorType.LOOKALIKE_DOMAIN })

        val upiRes = UrlTrustAnalyzer.inspect("upi://pay?pa=scammer@ybl&pn=Refund&am=4500&tn=refund")
        assertEquals("upi", upiRes.scheme)
        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, upiRes.category)
        assertTrue(upiRes.indicators.any { it.type == IndicatorType.URGENT_PAYMENT })
    }

    @Test
    fun privacyRedactor_masksOtpCardAadhaarPanPhoneAndEmail() {
        val raw = "Your OTP: 482910 for card 4111 2222 3333 4444 Aadhaar 1234 5678 9012 PAN ABCDE1234F call 9876543210 or mail user@example.com"
        val redacted = com.example.core.security.PrivacyRedactor.redactSensitiveInfo(raw)

        assertFalse(redacted.contains("482910"))
        assertFalse(redacted.contains("4111"))
        assertFalse(redacted.contains("1234 5678 9012"))
        assertFalse(redacted.contains("ABCDE1234F"))
        assertFalse(redacted.contains("9876543210"))
        assertFalse(redacted.contains("user@example.com"))
        assertTrue(redacted.contains("[REDACTED_CODE]"))
        assertTrue(redacted.contains("[REDACTED_PHONE]"))
    }

    @Test
    fun incidentReportBuilder_extractsCategoryAmountsPhonesAndUpi() {
        val report = com.example.domain.usecase.IncidentReportBuilder.build(
            "A caller from 9876543210 tricked me to send Rs 12,500 to scam@okicici for a fake UPI refund."
        )
        assertTrue(report.suspectedType.contains("UPI", ignoreCase = true))
        assertTrue(report.detectedAmounts.any { it.contains("12,500") })
        assertTrue(report.detectedPhones.any { it.contains("9876543210") })
        assertTrue(report.detectedUpiHandles.contains("scam@okicici"))
        assertTrue(report.callScriptFor1930.contains("12,500"))
        assertTrue(report.toShareableText().contains("1930"))
    }

    @Test
    fun bankHelplineDirectory_filtersByNameCodeAndNumber() {
        assertTrue(com.example.domain.usecase.BankHelplineDirectory.entries.size >= 10)
        val sbi = com.example.domain.usecase.BankHelplineDirectory.filter("SBI")
        assertEquals(1, sbi.size)
        assertEquals("18001234", sbi.first().helplineNumber)
        val helpline1930 = com.example.domain.usecase.BankHelplineDirectory.filter("1930")
        assertTrue(helpline1930.any { it.id == "cyber_1930" })
    }

    @Test
    fun panicPhraseDetector_matchesEnglishRegionalAndPunctuation() {
        val enMatch = com.example.domain.usecase.PanicPhraseDetector.detect("Please, help me! Someone is asking for my OTP.")
        assertEquals("help me", enMatch?.matchedPhrase)
        assertFalse(enMatch?.isCustomPhrase ?: true)

        val hinglishMatch = com.example.domain.usecase.PanicPhraseDetector.detect("Arre mujhe bachao yeh fake call hai")
        assertEquals("mujhe bachao", hinglishMatch?.matchedPhrase)

        val marathiMatch = com.example.domain.usecase.PanicPhraseDetector.detect("कृपया मदत करा आता")
        assertEquals("मदत करा", marathiMatch?.matchedPhrase)
    }

    @Test
    fun panicPhraseDetector_prioritizesCustomPhraseAndValidatesLength() {
        val match = com.example.domain.usecase.PanicPhraseDetector.detect(
            transcript = "Hold on I need to water the blue lotus right now",
            customPhrasesRaw = "blue lotus, call later"
        )
        assertEquals("blue lotus", match?.matchedPhrase)
        assertTrue(match?.isCustomPhrase ?: false)

        val parsed = com.example.domain.usecase.PanicPhraseDetector.parseCustomPhrases("ab, Blue Lotus!, blue lotus, check later")
        assertEquals(listOf("blue lotus", "check later"), parsed)

        val invalidErr = com.example.domain.usecase.PanicPhraseDetector.validateCustomInput("hi")
        assertTrue(!invalidErr.isNullOrBlank())

        val validClear = com.example.domain.usecase.PanicPhraseDetector.validateCustomInput("   ")
        assertEquals(null, validClear)

        val benign = com.example.domain.usecase.PanicPhraseDetector.detect("Let us meet for tea around five PM")
        assertEquals(null, benign)
    }
}

