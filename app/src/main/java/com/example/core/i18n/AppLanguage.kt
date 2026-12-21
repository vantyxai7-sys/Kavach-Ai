package com.example.core.i18n

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val usesDevanagari: Boolean
) {
    ENGLISH("en", "English", "English", false),
    HINDI("hi", "हिन्दी", "Hindi", true),
    MARATHI("mr", "मराठी", "Marathi", true);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

enum class AppThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): AppThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM
    }
}
