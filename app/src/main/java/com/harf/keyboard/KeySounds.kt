package com.harf.keyboard

/** أنماط أصوات المفاتيح وأسماء ملفاتها، مشتركة بين لوحة المفاتيح والتطبيق. */
object KeySounds {
    const val DEFAULT = "classic"
    val STYLES = listOf(
        "classic", "samsung", "pixel", "macbook",
        "luxury", "creamy", "velvet", "soft", "glass",
        "thock", "mech", "click", "laptop", "pluck", "bubble"
    )
    val KINDS = listOf("char", "space", "bksp", "enter")

    /** يحوّل اسم النمط المحفوظ إلى نمط صالح: «iphone» القديم صار «soft»، وأي نمط محذوف يرجع للأساسي. */
    fun style(raw: String): String = when {
        raw == "iphone" -> "soft"
        raw in STYLES -> raw
        else -> DEFAULT
    }

    fun kind(raw: String): String = if (raw in KINDS) raw else "char"

    fun asset(style: String, kind: String): String = "key_sounds/${style}_$kind.mp3"
}
