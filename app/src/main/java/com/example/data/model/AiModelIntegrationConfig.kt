package com.example.data.model

enum class IntegratedModelType(
    val id: String,
    val modelTag: String,
    val displayName: String,
    val description: String,
    val isCustom: Boolean = false
) {
    GEMINI_PRO(
        id = "gemini_pro",
        modelTag = "gemini-3.1-pro-preview",
        displayName = "Gemini 3.1 Pro",
        description = "উচ্চতর যুক্তি, গণিত, কোডিং ও গভীর বুদ্ধিমত্তা (Pro Reasoning)"
    ),
    GEMINI_FLASH_35(
        id = "gemini_flash_35",
        modelTag = "gemini-3.5-flash",
        displayName = "Gemini 3.5 Flash",
        description = "দ্রুত ও বহুমুখী সর্বাধুনিক সার্বজনীন মেধা (Balanced & Fast)"
    ),
    GEMINI_FLASH_LITE(
        id = "gemini_flash_lite",
        modelTag = "gemini-3.1-flash-lite-preview",
        displayName = "Gemini 3.1 Flash Lite",
        description = "অতি দ্রুত ও সংক্ষিপ্ত তাৎক্ষণিক রেসপন্স (Ultra Low Latency)"
    ),
    GEMINI_FLASH_LATEST(
        id = "gemini_flash_latest",
        modelTag = "gemini-flash-latest",
        displayName = "Gemini Flash Latest",
        description = "লেটেস্ট জেমিনি অপ্টিমাইজড ইঞ্জিন (Default Optimized Engine)"
    ),
    CUSTOM_MODEL(
        id = "custom_model",
        modelTag = "custom",
        displayName = "কাস্টম এআই মডেল (Custom Model/API)",
        description = "যেকোনো নিজস্ব মডেল বা REST/OpenAI কম্প্যাটিবল এন্ডপয়েন্ট ইন্টিগ্রেশন",
        isCustom = true
    )
}

enum class AiIntegrationMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    UNIFIED_SYNTHESIS(
        id = "unified_synthesis",
        title = "একীভূত মেধা (Unified Synthesis)",
        subtitle = "Newton এবং সংযুক্ত এআই মডেল একত্রে সমন্বয় করে সর্বশ্রেষ্ঠ ও সমৃদ্ধ উত্তর উপস্থাপন করবে"
    ),
    DUAL_COGNITIVE(
        id = "dual_cognitive",
        title = "দ্বৈত বুদ্ধিমত্তা (Dual Perspective)",
        subtitle = "Newton এর নিজস্ব আন্তরিক শৈলীর পাশাপাশি সংযুক্ত মডেলের বিশেষায়িত বিশ্লেষণ যুক্ত থাকবে"
    ),
    DIRECT_HYBRID(
        id = "direct_hybrid",
        title = "হাইব্রিড ব্যাকবোন (Direct Hybrid Engine)",
        subtitle = "Newton ব্যক্তিত্বকে ধরে রেখে সরাসরি সংযুক্ত মডেলের কোর ক্ষমতা ব্যবহার করবে"
    )
}

enum class CompanionSpecialty(
    val id: String,
    val title: String,
    val badge: String,
    val instructionHint: String
) {
    GENERAL_INTELLIGENCE(
        id = "general",
        title = "সার্বজনীন প্রজ্ঞা (All-round Intelligence)",
        badge = "Universal",
        instructionHint = "Focus on holistic, balanced, high-intelligence insights across all domains."
    ),
    CODING_DEVELOPMENT(
        id = "coding",
        title = "কোডিং ও সফটওয়্যার (Coding & STEM)",
        badge = "Code Expert",
        instructionHint = "Provide robust code architectures, clean algorithms, debug breakdowns, and production-ready snippets."
    ),
    DEEP_REASONING(
        id = "reasoning",
        title = "গভীর যুক্তি ও বিশ্লেষণ (Deep Logic)",
        badge = "Deep Logic",
        instructionHint = "Perform rigorous step-by-step reasoning, analytical decomposition, and logical validations."
    ),
    CREATIVE_WRITING(
        id = "creative",
        title = "সৃজনশীল চিন্তন (Creative & Visionary)",
        badge = "Creative",
        instructionHint = "Bring innovative ideas, captivating prose, vivid analogies, and visionary storytelling."
    ),
    BILINGUAL_EXPERT(
        id = "bilingual",
        title = "দ্বিভাষিক পারদর্শিতা (Bengali-English Mastery)",
        badge = "Bilingual",
        instructionHint = "Ensure pristine cross-lingual nuances between Bengali and English with cultural sensitivity."
    )
}

data class AiModelIntegrationConfig(
    val isEnabled: Boolean = true,
    val modelType: IntegratedModelType = IntegratedModelType.GEMINI_PRO,
    val integrationMode: AiIntegrationMode = AiIntegrationMode.UNIFIED_SYNTHESIS,
    val companionSpecialty: CompanionSpecialty = CompanionSpecialty.GENERAL_INTELLIGENCE,
    val customModelName: String = "",
    val customEndpointUrl: String = "",
    val customApiKey: String = "",
    val customSystemPrompt: String = ""
) {
    /**
     * Resolves the active model identifier to query.
     */
    fun resolvedModelTag(): String {
        return if (modelType.isCustom && customModelName.isNotBlank()) {
            customModelName.trim()
        } else {
            modelType.modelTag
        }
    }

    /**
     * Short display name for badges and UI top bars.
     */
    fun getBadgeTitle(): String {
        return if (!isEnabled) {
            "Newton Core"
        } else {
            val name = if (modelType.isCustom && customModelName.isNotBlank()) customModelName else modelType.displayName
            "Newton + $name (${companionSpecialty.badge})"
        }
    }
}
