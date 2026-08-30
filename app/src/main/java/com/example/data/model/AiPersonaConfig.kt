package com.example.data.model

enum class PersonaPreset(val id: String, val title: String, val description: String) {
    FRIENDLY("friendly", "বন্ধুত্বপূর্ণ ও স্বাভাবিক", "সহজ-সরল, আন্তরিক ও উষ্ণ কথোপকথন"),
    PROFESSIONAL("professional", "সংক্ষিপ্ত ও পেশাদার", "সরাসরি টু-দ্য-পয়েন্ট, নিখুঁত ও বাহুল্যবর্জিত"),
    ACADEMIC("academic", "শিক্ষক ও বিশ্লেষক", "ধাপে ধাপে উদাহরণসহ গভীর ব্যাখ্যা ও বিশ্লেষণ"),
    CREATIVE("creative", "সৃজনশীল ও গল্পকার", "কল্পনাপ্রবণ, চিত্তাকর্ষক ও প্রাণবন্ত ভাষা শৈলী"),
    CUSTOM("custom", "কাস্টম পারসোনা", "আপনার নিজের নির্দেশিকা ও পছন্দের টোন")
}

enum class VerbosityLevel(val id: String, val title: String, val hint: String) {
    CONCISE("concise", "সংক্ষিপ্ত", "১-৩ বাক্য বা বুলেট পয়েন্ট"),
    BALANCED("balanced", "পরিমিত", "স্বাভাবিক ও স্পষ্ট দৈর্ঘ্য"),
    DETAILED("detailed", "বিস্তারিত", "গভীর ও পূর্ণাঙ্গ ব্যাখ্যা")
}

enum class ToneStyle(val id: String, val title: String) {
    FRIENDLY("friendly", "বন্ধুত্বপূর্ণ (Warm & Friendly)"),
    FORMAL("formal", "আনুষ্ঠানিক (Formal & Polite)"),
    ENTHUSIASTIC("enthusiastic", "উৎসাহী ও ইতিবাচক (Enthusiastic)"),
    EMPATHETIC("empathetic", "সহমর্মী ও ধৈর্যশীল (Empathetic)")
}

data class AiPersonaConfig(
    val preset: PersonaPreset = PersonaPreset.FRIENDLY,
    val verbosity: VerbosityLevel = VerbosityLevel.BALANCED,
    val tone: ToneStyle = ToneStyle.FRIENDLY,
    val customInstructions: String = ""
)
