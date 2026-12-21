package com.example.feature.scanner

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.data.firebase.ScamAiExplainer
import com.example.data.firebase.ScreenshotOcrEngine
import com.example.domain.model.AiScamExplanation
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.CallShieldQuestion
import com.example.domain.model.LinkInspectionResult
import com.example.domain.model.MessageAssessment
import com.example.domain.model.ScanSourceType
import com.example.domain.usecase.DeterministicScamDetector
import com.example.domain.usecase.UrlTrustAnalyzer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AiExplainUiState {
    data object Idle : AiExplainUiState
    data object Loading : AiExplainUiState
    data class Success(val explanation: AiScamExplanation) : AiExplainUiState
    data class Error(val message: String) : AiExplainUiState
}

data class ScannerUiState(
    val messageInput: String = "",
    val lastAnalyzedInput: String = "",
    val currentAssessment: MessageAssessment? = null,
    val aiState: AiExplainUiState = AiExplainUiState.Idle,
    val selectedScreenshotUri: Uri? = null,
    val isRunningOcr: Boolean = false,
    val ocrExtractedText: String = "",
    val ocrError: String? = null,
    val urlInput: String = "",
    val linkInspectionResult: LinkInspectionResult? = null,
    val callShieldAnswers: Map<String, Boolean> = emptyMap()
)

class ScannerViewModel(
    private val aiExplainer: ScamAiExplainer,
    private val ocrEngine: ScreenshotOcrEngine
) : ViewModel() {

    val callShieldQuestions: List<CallShieldQuestion> = listOf(
        CallShieldQuestion(
            id = "q_otp_pin",
            question = "Is the caller asking for an OTP, UPI PIN, ATM PIN, or password?",
            whyItMatters = "Legitimate banks, UPI apps, and officials never ask for OTPs or PINs over a call.",
            highRisk = true
        ),
        CallShieldQuestion(
            id = "q_threat",
            question = "Is the caller threatening immediate action (arrest, account block, SIM cut, or power disconnection)?",
            whyItMatters = "Fear and fake urgency are designed to stop you from pausing or asking family.",
            highRisk = true
        ),
        CallShieldQuestion(
            id = "q_money",
            question = "Is the caller asking you to transfer money, pay a fee, or approve a UPI collect request?",
            whyItMatters = "Advance fees and 'verification transfers' are classic signs of financial fraud.",
            highRisk = true
        ),
        CallShieldQuestion(
            id = "q_install_app",
            question = "Is the caller telling you to install an app or open an .apk file?",
            whyItMatters = "Unverified apps can silently read your SMS OTPs and banking messages.",
            highRisk = true
        ),
        CallShieldQuestion(
            id = "q_screen_share",
            question = "Is the caller asking you to share your screen or install AnyDesk / TeamViewer?",
            whyItMatters = "Screen sharing lets someone watch your OTPs and control your phone remotely.",
            highRisk = true
        ),
        CallShieldQuestion(
            id = "q_secrecy",
            question = "Is the caller asking you to keep the call secret or stay on video call without telling family?",
            whyItMatters = "Isolating you from family is a hallmark of 'digital arrest' and impersonation scams.",
            highRisk = true
        )
    )

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    fun updateMessageInput(text: String) {
        _uiState.update { it.copy(messageInput = text.take(8_000)) }
    }

    fun clearMessageInput() {
        _uiState.update {
            it.copy(
                messageInput = "",
                aiState = AiExplainUiState.Idle
            )
        }
    }

    fun analyzeMessage(
        textOverride: String? = null,
        sourceType: ScanSourceType = ScanSourceType.MESSAGE,
        onCompleted: (MessageAssessment) -> Unit = {}
    ) {
        val text = (textOverride ?: _uiState.value.messageInput).trim()
        val assessment = DeterministicScamDetector.analyze(text, sourceType)
        _uiState.update {
            it.copy(
                messageInput = text,
                lastAnalyzedInput = text,
                currentAssessment = assessment,
                aiState = AiExplainUiState.Idle
            )
        }
        onCompleted(assessment)
    }

    fun requestAiExplanation(
        language: AppLanguage,
        onMetadataUpdate: (MessageAssessment) -> Unit = {}
    ) {
        val assessment = _uiState.value.currentAssessment ?: return
        val text = _uiState.value.lastAnalyzedInput.ifBlank { _uiState.value.messageInput }
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(aiState = AiExplainUiState.Loading) }
            val result = aiExplainer.explain(
                untrustedMessageText = text,
                localAssessment = assessment,
                language = language
            )
            result.fold(
                onSuccess = { explanation ->
                    val updated = assessment.copy(
                        category = explanation.category,
                        aiExplanation = explanation
                    )
                    _uiState.update {
                        it.copy(
                            currentAssessment = updated,
                            aiState = AiExplainUiState.Success(explanation)
                        )
                    }
                    onMetadataUpdate(updated)
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            aiState = AiExplainUiState.Error(
                                err.localizedMessage
                                    ?: "Gemini AI explanation is currently unavailable. Your local offline assessment remains valid."
                            )
                        )
                    }
                }
            )
        }
    }

    fun setScreenshotUri(uri: Uri?) {
        _uiState.update {
            it.copy(
                selectedScreenshotUri = uri,
                ocrExtractedText = "",
                ocrError = null
            )
        }
    }

    fun runScreenshotOcr(preferDevanagari: Boolean, onExtracted: () -> Unit) {
        val uri = _uiState.value.selectedScreenshotUri ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isRunningOcr = true, ocrError = null) }
            val result = ocrEngine.extractText(uri, preferDevanagari)
            result.fold(
                onSuccess = { extracted ->
                    _uiState.update {
                        it.copy(
                            isRunningOcr = false,
                            ocrExtractedText = extracted,
                            ocrError = null
                        )
                    }
                    onExtracted()
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isRunningOcr = false,
                            ocrError = err.localizedMessage ?: "Unable to read text from this screenshot."
                        )
                    }
                }
            )
        }
    }

    fun updateOcrExtractedText(text: String) {
        _uiState.update { it.copy(ocrExtractedText = text.take(8_000)) }
    }

    fun updateUrlInput(url: String) {
        _uiState.update { it.copy(urlInput = url.take(2_000)) }
    }

    fun inspectUrl(onCompleted: (LinkInspectionResult) -> Unit = {}) {
        val result = UrlTrustAnalyzer.inspect(_uiState.value.urlInput)
        _uiState.update { it.copy(linkInspectionResult = result) }
        onCompleted(result)
    }

    fun answerCallShieldQuestion(questionId: String, answerYes: Boolean) {
        _uiState.update {
            it.copy(callShieldAnswers = it.callShieldAnswers + (questionId to answerYes))
        }
    }

    fun resetCallShield() {
        _uiState.update { it.copy(callShieldAnswers = emptyMap()) }
    }

    fun evaluateCallShieldCategory(answers: Map<String, Boolean>): AssessmentCategory {
        if (answers.isEmpty()) return AssessmentCategory.NOT_ENOUGH_TO_ASSESS
        val yesCount = answers.values.count { it }
        return when {
            yesCount >= 2 -> AssessmentCategory.STRONG_WARNING_SIGNS
            yesCount == 1 -> AssessmentCategory.PAUSE_AND_VERIFY
            else -> AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS
        }
    }
}
