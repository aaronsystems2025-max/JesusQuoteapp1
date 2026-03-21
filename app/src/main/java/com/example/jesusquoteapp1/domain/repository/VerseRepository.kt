package com.example.jesusquoteapp1.domain.repository

import com.example.jesusquoteapp1.data.model.BibleBook
import com.example.jesusquoteapp1.data.model.Verse
import kotlinx.coroutines.flow.Flow

interface VerseRepository {

    // ── Verse queries ──────────────────────────────────────────
    suspend fun getAllVerses(): List<Verse>
    suspend fun getRandomVerse(): Verse
    suspend fun getVerseById(id: String): Verse?
    suspend fun getVersesByCategory(category: String): List<Verse>
    suspend fun getMorningVerses(): List<Verse>
    suspend fun getEveningVerses(): List<Verse>
    suspend fun searchVerses(query: String): List<Verse>

    // ── Bible reader ───────────────────────────────────────────
    suspend fun getBooks(): List<BibleBook>
    suspend fun getChapterCount(bookName: String): Int
    suspend fun getVersesForChapter(bookName: String, chapter: Int): List<Verse>
    suspend fun getVerse(bookName: String, chapter: Int, verseNum: Int): Verse?

    // ── Reading position ───────────────────────────────────────
    suspend fun saveReadingPosition(book: String, chapter: Int)
    fun getLastReadBook(): Flow<String>
    fun getLastReadChapter(): Flow<Int>

    // ── Preferences ────────────────────────────────────────────
    fun getLanguage(): Flow<String>
    suspend fun setLanguage(lang: String)

    fun getFontSize(): Flow<Float>
    suspend fun setFontSize(size: Float)

    fun getReadingTheme(): Flow<String>
    suspend fun setReadingTheme(theme: String)

    fun isDarkMode(): Flow<Boolean>
    suspend fun setDarkMode(enabled: Boolean)

    // ── Notifications ──────────────────────────────────────────
    fun getNotificationsEnabled(): Flow<Boolean>
    suspend fun setNotificationsEnabled(enabled: Boolean)

    /** Persisted reminder hour (0-23) */
    fun getNotificationHour(): Flow<Int>
    suspend fun setNotificationHour(hour: Int)

    /** Persisted reminder minute (0-59) */
    fun getNotificationMinute(): Flow<Int>
    suspend fun setNotificationMinute(minute: Int)

    // ── Streak ─────────────────────────────────────────────────
    suspend fun updateStreak(): Int
    fun getStreak(): Flow<Int>

    // ── Favorites ──────────────────────────────────────────────
    suspend fun toggleFavorite(verseId: String): Boolean
    fun getFavorites(): Flow<Set<String>>
    suspend fun isFavorite(verseId: String): Boolean

    // ── Notes ──────────────────────────────────────────────────
    suspend fun saveNote(verseId: String, note: String)
    fun getNote(verseId: String): Flow<String>
}