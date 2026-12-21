package com.example.domain.usecase

import com.example.domain.model.AiIndicatorExplanation
import com.example.domain.model.AiScamExplanation
import com.example.domain.model.AssessmentCategory
import org.json.JSONObject

/**
 * Validates and sanitizes structured JSON returned by Gemini AI Logic.
 * Enforces safety invariants:
 * - Never allows AI to downgrade STRONG_WARNING_SIGNS to NO_OBVIOUS_WARNING_SIGNS.
 * - Rejects malformed or empty payloads cleanly.
 * - Never lets AI claim "100% safe" or guarantee legitimacy.
 */
object AiOutputValidator {

    private val forbiddenGuaranteePatterns = listOf(
        Regex("""100%\s*safe""", RegexOption.IGNORE_CASE),
        Regex("""guaranteed\s*(to\s*be\s*)?(safe|legitimate|genuine)""", RegexOption.IGNORE_CASE),
        Regex("""definitely\s*(safe|genuine|legitimate)""", RegexOption.IGNORE_CASE)
    )

    fun parseAndValidate(
        rawJson: String,
        deterministicCategory: AssessmentCategory,
        modelUsed: String
    ): Result<AiScamExplanation> {
        if (rawJson.isBlank()) {
            return Result.failure(IllegalArgumentException("AI returned an empty response."))
        }

        return try {
            val json = JSONObject(rawJson)

            val rawCategory = json.optString("assessmentCategory", "").trim().uppercase()
            val parsedCategory = AssessmentCategory.entries.firstOrNull { it.name == rawCategory }
                ?: deterministicCategory

            // Safety invariant: AI cannot downgrade a strong deterministic warning to no-warning.
            val safeCategory = enforceCategoryFloor(
                aiCategory = parsedCategory,
                deterministicCategory = deterministicCategory
            )

            val shortExplanation = sanitizeSafetyCopy(
                json.optString("shortExplanation", "").trim()
            )
            if (shortExplanation.length < 10) {
                return Result.failure(IllegalArgumentException("AI response missing clear explanation."))
            }

            val indicatorsArray = json.optJSONArray("detectedIndicators")
            val parsedIndicators = mutableListOf<AiIndicatorExplanation>()
            if (indicatorsArray != null) {
                for (i in 0 until indicatorsArray.length().coerceAtMost(12)) {
                    val item = indicatorsArray.optJSONObject(i) ?: continue
                    val name = item.optString("indicator", "").trim()
                    val exp = sanitizeSafetyCopy(item.optString("explanation", "").trim())
                    if (name.isNotBlank() && exp.isNotBlank()) {
                        parsedIndicators.add(AiIndicatorExplanation(name, exp))
                    }
                }
            }

            val verifySteps = extractStringList(json, "recommendedVerificationSteps")
            val avoidSteps = extractStringList(json, "thingsToAvoid")
            if (verifySteps.isEmpty() || avoidSteps.isEmpty()) {
                return Result.failure(IllegalArgumentException("AI response missing verification or safety steps."))
            }

            val confidence = sanitizeSafetyCopy(
                json.optString("confidenceDescription", "Pattern-based AI explanation; not verified evidence.").trim()
            )
            val limitations = sanitizeSafetyCopy(
                json.optString(
                    "limitations",
                    "AI explanations cannot independently verify sender identity or guarantee safety."
                ).trim()
            )

            Result.success(
                AiScamExplanation(
                    category = safeCategory,
                    shortExplanation = shortExplanation,
                    detectedIndicators = parsedIndicators,
                    recommendedVerificationSteps = verifySteps,
                    thingsToAvoid = avoidSteps,
                    confidenceDescription = confidence.ifBlank { "Pattern-based AI explanation." },
                    limitations = limitations.ifBlank { "AI cannot prove whether a sender is genuine." },
                    modelUsed = modelUsed
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalArgumentException("AI returned invalid structured data: ${e.message}", e))
        }
    }

    internal fun enforceCategoryFloor(
        aiCategory: AssessmentCategory,
        deterministicCategory: AssessmentCategory
    ): AssessmentCategory {
        if (deterministicCategory == AssessmentCategory.STRONG_WARNING_SIGNS) {
            return AssessmentCategory.STRONG_WARNING_SIGNS
        }
        if (deterministicCategory == AssessmentCategory.PAUSE_AND_VERIFY &&
            (aiCategory == AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS ||
                aiCategory == AssessmentCategory.NOT_ENOUGH_TO_ASSESS)
        ) {
            return AssessmentCategory.PAUSE_AND_VERIFY
        }
        return aiCategory
    }

    private fun extractStringList(json: JSONObject, key: String): List<String> {
        val array = json.optJSONArray(key) ?: return emptyList()
        return (0 until array.length().coerceAtMost(8))
            .mapNotNull { idx -> array.optString(idx, "").trim().takeIf { it.isNotBlank() } }
            .map { sanitizeSafetyCopy(it) }
    }

    private fun sanitizeSafetyCopy(text: String): String {
        var result = text
        for (pattern in forbiddenGuaranteePatterns) {
            result = pattern.replace(result, "without obvious warning signs (not guaranteed safe)")
        }
        return result
    }
}
