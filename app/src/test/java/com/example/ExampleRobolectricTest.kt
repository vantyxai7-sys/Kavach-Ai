package com.example

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.core.design.KavachTheme
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.EnglishKavachStrings
import com.example.core.i18n.LocalKavachStrings
import com.example.data.firebase.ScamAiExplainer
import com.example.domain.model.AiScamExplanation
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.CallShieldQuestion
import com.example.domain.model.MessageAssessment
import com.example.domain.usecase.DeterministicScamDetector
import com.example.feature.callshield.CallShieldScreen
import com.example.feature.emergency.EmergencyCentreScreen
import com.example.feature.emergency.EmergencyVoiceScreen
import com.example.feature.family.FamilyInvitationsScreen
import com.example.feature.scanner.AnalysisResultScreen
import com.example.feature.scanner.AiExplainUiState
import com.example.feature.scanner.MessageCheckerScreen
import com.example.feature.scanner.ScamDnaScreen
import com.example.feature.settings.LanguageSettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appNameStringResourceIsKavach() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Kavach", appName)
    }

    @Test
    fun messageChecker_toAnalysisResult_andScamDnaFlow() {
        composeRule.setContent {
            CompositionLocalProvider(LocalKavachStrings provides EnglishKavachStrings) {
                KavachTheme(darkTheme = false) {
                    var step by remember { mutableStateOf("input") }
                    var input by remember { mutableStateOf("") }
                    var assessment by remember { mutableStateOf(DeterministicScamDetector.analyze("")) }

                    when (step) {
                        "input" -> MessageCheckerScreen(
                            messageInput = input,
                            isOnline = true,
                            onInputChange = { input = it },
                            onClear = { input = "" },
                            onAnalyze = {
                                assessment = DeterministicScamDetector.analyze(input)
                                step = "result"
                            },
                            onBack = {}
                        )
                        "result" -> AnalysisResultScreen(
                            assessment = assessment,
                            aiState = AiExplainUiState.Idle,
                            isOnline = true,
                            aiConsentDefaultOn = false,
                            onRequestAiExplanation = {},
                            onOpenScamDna = { step = "dna" },
                            onOpenEmergency = {},
                            onCheckAnother = { step = "input" },
                            onBack = { step = "input" }
                        )
                        "dna" -> ScamDnaScreen(
                            assessment = assessment,
                            onBack = { step = "result" }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("message_checker_input").performTextInput(
            "URGENT: Your bank account will be blocked today. Update KYC at http://sbi-kyc.xyz and send OTP."
        )
        composeRule.onNodeWithTag("message_analyse_btn").performClick()

        composeRule.onNodeWithTag("assessment_category_banner").assertIsDisplayed()
        composeRule.onNodeWithText("STRONG WARNING SIGNS", substring = true).assertIsDisplayed()

        composeRule.onNodeWithTag("open_scam_dna_btn").performClick()
        composeRule.onNodeWithTag("scam_dna_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("indicator_card_OTP_REQUEST").assertIsDisplayed()
    }

    @Test
    fun callShield_answersUpdateRiskBanner() {
        val questions = listOf(
            CallShieldQuestion("q1", "Is the caller asking for an OTP?", "Banks never ask for OTPs.", true),
            CallShieldQuestion("q2", "Is the caller threatening arrest?", "Threats stop you from thinking calmly.", true)
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalKavachStrings provides EnglishKavachStrings) {
                KavachTheme(darkTheme = false) {
                    var answers by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
                    val yesCount = answers.values.count { it }
                    val cat = when {
                        answers.isEmpty() -> AssessmentCategory.NOT_ENOUGH_TO_ASSESS
                        yesCount >= 2 -> AssessmentCategory.STRONG_WARNING_SIGNS
                        yesCount == 1 -> AssessmentCategory.PAUSE_AND_VERIFY
                        else -> AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS
                    }
                    CallShieldScreen(
                        questions = questions,
                        answers = answers,
                        category = cat,
                        onAnswer = { id, yes -> answers = answers + (id to yes) },
                        onReset = { answers = emptyMap() },
                        onOpenEmergency = {},
                        onBack = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("call_shield_screen")
            .performScrollToNode(hasTestTag("call_q_q1_yes"))
        composeRule.onNodeWithTag("call_q_q1_yes").performClick()
        composeRule.onNodeWithTag("call_shield_screen")
            .performScrollToNode(hasTestTag("call_shield_result_banner"))
        composeRule.onNodeWithText("PAUSE AND VERIFY", substring = true).assertIsDisplayed()

        composeRule.onNodeWithTag("call_shield_screen")
            .performScrollToNode(hasTestTag("call_q_q2_yes"))
        composeRule.onNodeWithTag("call_q_q2_yes").performClick()
        composeRule.onNodeWithTag("call_shield_screen")
            .performScrollToNode(hasTestTag("call_shield_result_banner"))
        composeRule.onNodeWithText("STRONG WARNING SIGNS", substring = true).assertIsDisplayed()
    }

    @Test
    fun callShield_panicCardRendersAndSavesCustomSafePhrase() {
        var savedPhrase = ""
        composeRule.setContent {
            CompositionLocalProvider(LocalKavachStrings provides EnglishKavachStrings) {
                KavachTheme(darkTheme = false) {
                    CallShieldScreen(
                        questions = emptyList(),
                        answers = emptyMap(),
                        category = AssessmentCategory.NOT_ENOUGH_TO_ASSESS,
                        onAnswer = { _, _ -> },
                        onReset = {},
                        onOpenEmergency = {},
                        onBack = {},
                        language = AppLanguage.ENGLISH,
                        customPanicPhrase = savedPhrase,
                        onSaveCustomPanicPhrase = { savedPhrase = it }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("call_shield_panic_listen_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("call_shield_custom_phrase_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("call_shield_custom_phrase_input").performScrollTo().performTextInput("blue lotus")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("call_shield_save_phrase_btn").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals("blue lotus", savedPhrase)
    }

    @Test
    fun emergencyCentre_requiresExplicitConfirmationBeforeDialing1930() {
        composeRule.setContent {
            CompositionLocalProvider(LocalKavachStrings provides EnglishKavachStrings) {
                KavachTheme(darkTheme = false) {
                    EmergencyCentreScreen(
                        onOpenEmergencyVoice = {},
                        onBack = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("emergency_dial_1930_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("National Cyber Crime Helpline", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("confirm_dial_1930_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("cancel_dial_1930_btn").performClick()
    }

    @Test
    fun emergencyVoice_buildsOfflineIncidentReportAndConfirms1930Dial() {
        val noOpAi = object : ScamAiExplainer {
            override suspend fun explain(
                untrustedMessageText: String,
                localAssessment: MessageAssessment,
                language: AppLanguage
            ): Result<AiScamExplanation> = Result.failure(UnsupportedOperationException("offline"))
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalKavachStrings provides EnglishKavachStrings) {
                KavachTheme(darkTheme = false) {
                    EmergencyVoiceScreen(
                        language = AppLanguage.ENGLISH,
                        isOnline = false,
                        consentCloudAi = false,
                        aiExplainer = noOpAi,
                        onEnableCloudAiConsent = {},
                        onBack = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("emergency_chip_upi_debit_fraud").performClick()
        composeRule.onNodeWithTag("emergency_voice_screen")
            .performScrollToNode(hasText("Ready-to-Read 1930 Call Script", substring = true))
        composeRule.onNodeWithText("Ready-to-Read 1930 Call Script", substring = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("emergency_voice_screen")
            .performScrollToNode(hasTestTag("emergency_voice_dial_1930_btn"))
        composeRule.onNodeWithTag("emergency_voice_dial_1930_btn").performClick()
        composeRule.onNodeWithTag("voice_confirm_dial_1930_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("voice_cancel_dial_1930_btn").performClick()
    }

    @Test
    fun familyInvitations_acceptsDotSeparatedInviteCode() {
        var lookedUp = ""
        composeRule.setContent {
            CompositionLocalProvider(LocalKavachStrings provides EnglishKavachStrings) {
                KavachTheme(darkTheme = false) {
                    FamilyInvitationsScreen(
                        currentUserId = "u1",
                        activeFamily = null,
                        sentInvitations = emptyList(),
                        latestInviteCode = null,
                        lookedUpInvitation = null,
                        isBusy = false,
                        errorMessage = null,
                        statusMessage = null,
                        onSendInvitation = { _, _ -> },
                        onLookupCode = { lookedUp = it },
                        onAcceptInvitation = {},
                        onDeclineInvitation = {},
                        onBack = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("invite_code_input").performTextInput("fam123.inv456")
        composeRule.onNodeWithTag("lookup_invite_btn").assertIsEnabled().performClick()
        assertEquals("fam123.inv456", lookedUp)
    }

    @Test
    fun languageSettings_selectsHindiAndMarathi() {
        var selected = AppLanguage.ENGLISH
        composeRule.setContent {
            CompositionLocalProvider(LocalKavachStrings provides EnglishKavachStrings) {
                KavachTheme(darkTheme = false) {
                    LanguageSettingsScreen(
                        currentLanguage = selected,
                        onSelectLanguage = { selected = it },
                        onBack = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("language_option_hi").performClick()
        assertEquals(AppLanguage.HINDI, selected)
        composeRule.onNodeWithTag("language_option_mr").performClick()
        assertEquals(AppLanguage.MARATHI, selected)
    }

    @Test
    fun aiOutputValidator_parsesJsonSanitizesGuaranteeAndRejectsMalformed() {
        val rawJson = """
            {
              "assessmentCategory": "NO_OBVIOUS_WARNING_SIGNS",
              "shortExplanation": "This message is 100% safe and genuine.",
              "detectedIndicators": [
                {"indicator": "OTP Request", "explanation": "Asks for a one-time code."}
              ],
              "recommendedVerificationSteps": ["Verify inside your official bank app."],
              "thingsToAvoid": ["Do not share any OTP."],
              "confidenceDescription": "Based on the text provided.",
              "limitations": "Cannot guarantee authenticity."
            }
        """.trimIndent()

        val parsed = com.example.domain.usecase.AiOutputValidator.parseAndValidate(
            rawJson = rawJson,
            deterministicCategory = AssessmentCategory.STRONG_WARNING_SIGNS,
            modelUsed = "gemini-4-carbon"
        )
        org.junit.Assert.assertTrue(parsed.isSuccess)
        val explanation = parsed.getOrThrow()
        assertEquals(AssessmentCategory.STRONG_WARNING_SIGNS, explanation.category)
        org.junit.Assert.assertFalse(explanation.shortExplanation.contains("100% safe", ignoreCase = true))

        val malformed = com.example.domain.usecase.AiOutputValidator.parseAndValidate(
            rawJson = "not valid json",
            deterministicCategory = AssessmentCategory.PAUSE_AND_VERIFY,
            modelUsed = "gemini-4-carbon"
        )
        org.junit.Assert.assertTrue(malformed.isFailure)
    }
}
