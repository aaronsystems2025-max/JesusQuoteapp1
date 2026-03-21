package com.example.jesusquoteapp1.data.model

/**
 * Verse — unified data model used across the entire app.
 *
 * FIX: Added all fields required by BibleJsonDataSource, ReadingViewModel,
 * and the original MainActivity features (mood, isMorning, category, multilingual).
 */
data class Verse(
    val id: String,
    val textEn: String,
    val textTa: String = "",
    val textHi: String = "",
    val reference: String,
    val book: String = "",
    val chapter: Int = 0,
    val verse: Int = 0,
    val category: String = "",
    val isMorning: Boolean = true,
    val mood: List<String> = emptyList(),
) {
    /** Short reference for display on HomeScreen */
    fun getShortReference(): String = reference

    /**
     * Returns localized verse text — used by ShareHelper.
     * Falls back to English if Tamil/Hindi translation is blank.
     */
    fun getDisplayText(langCode: String = "en"): String = when (langCode) {
        "ta" -> textTa.ifBlank { textEn }
        "hi" -> textHi.ifBlank { textEn }
        else -> textEn
    }

    /**
     * Returns verse text wrapped in curly quotes — used by VerseCard.
     * Delegates to getDisplayText() so language selection works everywhere.
     */
    fun getFormattedVerse(langCode: String = "en"): String =
        "\u201c${getDisplayText(langCode)}\u201d"

    /** Alias kept for internal use / ReadingScreen */
    fun localizedText(langCode: String): String = getDisplayText(langCode)

    companion object {
        /** Safe empty sentinel — used as the initial/loading state in ViewModels */
        val EMPTY = Verse(
            id        = "",
            textEn    = "Loading verse…",
            reference = ""
        )
    }
}

/**
 * BibleBook — represents a book of the Bible with its chapter count.
 * Used by ReadingViewModel and BookPickerSheet.
 */
data class BibleBook(
    val name: String,
    val chapterCount: Int,
    val testament: Testament
)

enum class Testament { OLD, NEW }

/**
 * VerseCategories — string constants used by ExploreViewModel and BibleJsonDataSource.
 * FIX: ExploreViewModel imported this but the object didn't exist, causing
 * "Unresolved reference 'VerseCategories'" compile errors.
 */
object VerseCategories {
    const val ALL       = "ALL"
    const val ANXIETY   = "ANXIETY"
    const val HOPE      = "HOPE"
    const val FAITH     = "FAITH"
    const val STRENGTH  = "STRENGTH"
    const val HEALING   = "HEALING"
    const val PEACE     = "PEACE"
    const val WISDOM    = "WISDOM"
    const val LOVE      = "LOVE"

    val ALL_CATEGORIES = listOf(ALL, ANXIETY, HOPE, FAITH, STRENGTH, HEALING, PEACE, WISDOM, LOVE)

    fun emojiFor(category: String): String = when (category) {
        ALL      -> "📖"
        ANXIETY  -> "😔"
        HOPE     -> "🌅"
        FAITH    -> "🙏"
        STRENGTH -> "💪"
        HEALING  -> "❤️"
        PEACE    -> "☮️"
        WISDOM   -> "💡"
        LOVE     -> "💛"
        else     -> "📖"
    }

    fun labelFor(category: String): String =
        category.lowercase().replaceFirstChar { it.uppercase() }
}