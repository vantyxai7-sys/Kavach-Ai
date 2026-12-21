package com.example.core.navigation

object KavachRoutes {
    // Onboarding & Auth
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val FORGOT_PASSWORD = "forgot_password"

    // 5 Primary Bottom Navigation Destinations
    const val HOME = "home"
    const val SCAN_HUB = "scan_hub"
    const val FAMILY = "family"
    const val ACADEMY = "academy"
    const val PROFILE = "profile"

    // Scanner Sub-screens
    const val MESSAGE_CHECKER = "message_checker"
    const val ANALYSIS_RESULT = "analysis_result"
    const val SCAM_DNA = "scam_dna"
    const val SCREENSHOT_INTELLIGENCE = "screenshot_intelligence"
    const val SCREENSHOT_OCR_REVIEW = "screenshot_ocr_review"
    const val DIGITAL_TRUST_SCANNER = "digital_trust_scanner"
    const val LINK_ANALYSIS_RESULT = "link_analysis_result"

    // Manual Call Shield
    const val CALL_SHIELD = "call_shield"

    // Family Circle Sub-screens
    const val CREATE_FAMILY = "create_family"
    const val FAMILY_INVITATIONS = "family_invitations"
    const val FAMILY_MEMBER_DETAILS = "family_member_details/{familyId}/{memberUid}"
    const val TRUSTED_CONTACTS = "trusted_contacts"

    fun familyMemberDetails(familyId: String, memberUid: String) =
        "family_member_details/$familyId/$memberUid"

    // Human Firewall Academy Sub-screens
    const val LEARNING_MODULE = "learning_module/{moduleId}"
    const val KNOWLEDGE_CHECK = "knowledge_check/{moduleId}"

    fun learningModule(moduleId: String) = "learning_module/$moduleId"
    fun knowledgeCheck(moduleId: String) = "knowledge_check/$moduleId"

    // Emergency & Activity
    const val EMERGENCY_CENTRE = "emergency_centre"
    const val EMERGENCY_VOICE = "emergency_voice"
    const val ACTIVITY_HISTORY = "activity_history"

    // Profile, Privacy & Settings Sub-screens
    const val EDIT_PROFILE = "edit_profile"
    const val NOTIFICATIONS = "notifications"
    const val PRIVACY_CENTRE = "privacy_centre"
    const val DATA_EXPORT = "data_export"
    const val DELETE_ACCOUNT = "delete_account"
    const val LANGUAGE_SETTINGS = "language_settings"
    const val THEME_SETTINGS = "theme_settings"
    const val HELP_SUPPORT = "help_support"
    const val ABOUT_KAVACH = "about_kavach"
    const val LEGAL_TERMS_PRIVACY = "legal_terms_privacy"

    val bottomNavRoutes = setOf(HOME, SCAN_HUB, FAMILY, ACADEMY, PROFILE)
}
