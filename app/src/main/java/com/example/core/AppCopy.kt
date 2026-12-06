package com.example.core

enum class AppLanguage(val code: String, val labelBn: String, val labelEn: String) {
    BANGLA("bn", "বাংলা", "Bangla"),
    ENGLISH("en", "ইংরেজি", "English")
}

object AppCopy {
    fun pick(lang: AppLanguage, bn: String, en: String): String =
        if (lang == AppLanguage.BANGLA) bn else en

    fun toBanglaDigits(input: String): String {
        val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') sb.append(bnDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun formatNumber(lang: AppLanguage, value: Int): String =
        if (lang == AppLanguage.BANGLA) toBanglaDigits(value.toString()) else value.toString()

    fun formatMarks(lang: AppLanguage, value: Double): String {
        val raw = if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
        return if (lang == AppLanguage.BANGLA) toBanglaDigits(raw) else raw
    }
}
