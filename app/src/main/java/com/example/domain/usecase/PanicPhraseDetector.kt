package com.example.domain.usecase

/**
 * Result returned when a spoken transcript contains a panic phrase.
 */
data class PanicPhraseMatch(
    val matchedPhrase: String,
    val isCustomPhrase: Boolean,
    val transcript: String
)

/**
 * Pure offline detector for voice-activated Emergency Call Shield panic phrases.
 * Supports built-in English, Hinglish, Hindi (Devanagari), and Marathi (Devanagari) phrases
 * plus optional user-defined discreet safe words/phrases (3+ characters).
 */
object PanicPhraseDetector {

    const val MIN_CUSTOM_PHRASE_LENGTH = 3
    const val MAX_CUSTOM_PHRASE_LENGTH = 48

    val defaultEnglishPhrases: List<String> = listOf(
        "kavach help",
        "emergency kavach",
        "help me",
        "scam call",
        "fraud call",
        "digital arrest",
        "call police",
        "activate shield",
        "stop scam"
    )

    val defaultRegionalPhrases: List<String> = listOf(
        "bachao",
        "mujhe bachao",
        "madad karo",
        "madat kara",
        "dhoka",
        "बचाओ",
        "मुझे बचाओ",
        "मदद करो",
        "मदत करा",
        "फसवणूक",
        "कवच मदद",
        "कवच मदत"
    )

    val allDefaultPhrases: List<String> = (defaultEnglishPhrases + defaultRegionalPhrases)
        .sortedByDescending { it.length }

    /**
     * Parses a comma-separated custom phrase string into sanitized, normalized unique phrases
     * of at least [MIN_CUSTOM_PHRASE_LENGTH] characters to reduce false positives.
     */
    fun parseCustomPhrases(rawCustomInput: String): List<String> {
        if (rawCustomInput.isBlank()) return emptyList()
        return rawCustomInput
            .split(",", ";", "\n")
            .map { normalize(it) }
            .filter { it.length >= MIN_CUSTOM_PHRASE_LENGTH }
            .map { it.take(MAX_CUSTOM_PHRASE_LENGTH) }
            .distinct()
            .take(5)
    }

    /**
     * Checks [transcript] against user-defined custom phrases first, then built-in default phrases.
     */
    fun detect(transcript: String, customPhrasesRaw: String = ""): PanicPhraseMatch? {
        val normalizedTranscript = normalize(transcript)
        if (normalizedTranscript.isBlank()) return null

        val paddedTranscript = " $normalizedTranscript "

        // 1. Check custom user-configured phrases first
        for (custom in parseCustomPhrases(customPhrasesRaw)) {
            if (containsPhrase(paddedTranscript, custom)) {
                return PanicPhraseMatch(
                    matchedPhrase = custom,
                    isCustomPhrase = true,
                    transcript = transcript.trim()
                )
            }
        }

        // 2. Check built-in English & regional phrases
        for (phrase in allDefaultPhrases) {
            val normalizedPhrase = normalize(phrase)
            if (normalizedPhrase.isNotBlank() && containsPhrase(paddedTranscript, normalizedPhrase)) {
                return PanicPhraseMatch(
                    matchedPhrase = phrase,
                    isCustomPhrase = false,
                    transcript = transcript.trim()
                )
            }
        }

        return null
    }

    /**
     * Validates a single or comma-separated custom phrase input for UI feedback.
     */
    fun validateCustomInput(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null // Empty clears custom phrase cleanly
        val parsed = parseCustomPhrases(trimmed)
        if (parsed.isEmpty()) {
            return "Enter a phrase with at least $MIN_CUSTOM_PHRASE_LENGTH characters (e.g., \"blue lotus\" or \"check later\")."
        }
        return null
    }

    fun normalize(text: String): String {
        return text
            .lowercase()
            .replace(Regex("""[^\p{L}\p{M}\p{N}\s]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun containsPhrase(paddedTranscript: String, normalizedPhrase: String): Boolean {
        return paddedTranscript.contains(" $normalizedPhrase ")
    }
}
