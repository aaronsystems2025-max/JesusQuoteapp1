package com.example.jesusquoteapp1.data.repository

import com.example.jesusquoteapp1.data.datasource.BibleJsonDataSource
import com.example.jesusquoteapp1.data.datasource.LocalDataSource
import com.example.jesusquoteapp1.data.model.BibleBook
import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VerseRepositoryImpl @Inject constructor(
    private val jsonDataSource: BibleJsonDataSource,
    private val localDataSource: LocalDataSource
) : VerseRepository {

    // ── Verse queries ─────────────────────────────────────────
    override suspend fun getAllVerses(): List<Verse> =
        jsonDataSource.loadVerses()

    override suspend fun getRandomVerse(): Verse =
        jsonDataSource.getRandomVerse()

    override suspend fun getVerseById(id: String): Verse? =
        jsonDataSource.getVerseById(id)

    override suspend fun getVersesByCategory(category: String): List<Verse> =
        jsonDataSource.getVersesByCategory(category)

    override suspend fun getMorningVerses(): List<Verse> =
        jsonDataSource.getMorningVerses()

    override suspend fun getEveningVerses(): List<Verse> =
        jsonDataSource.getEveningVerses()

    override suspend fun searchVerses(query: String): List<Verse> =
        jsonDataSource.searchVerses(query)

    // ── Bible reader ──────────────────────────────────────────
    override suspend fun getBooks(): List<BibleBook> =
        jsonDataSource.getBooks()

    override suspend fun getChapterCount(bookName: String): Int =
        jsonDataSource.getChapterCount(bookName)

    override suspend fun getVersesForChapter(bookName: String, chapter: Int): List<Verse> =
        jsonDataSource.getVersesForChapter(bookName, chapter)

    override suspend fun getVerse(bookName: String, chapter: Int, verseNum: Int): Verse? =
        jsonDataSource.getVerse(bookName, chapter, verseNum)

    // ── Reading position ──────────────────────────────────────
    override suspend fun saveReadingPosition(book: String, chapter: Int) =
        localDataSource.saveReadingPosition(book, chapter)

    override fun getLastReadBook(): Flow<String> =
        localDataSource.getLastReadBook()

    override fun getLastReadChapter(): Flow<Int> =
        localDataSource.getLastReadChapter()

    // ── Preferences ───────────────────────────────────────────
    override fun getLanguage(): Flow<String> =
        localDataSource.getLanguage()

    override suspend fun setLanguage(lang: String) =
        localDataSource.setLanguage(lang)

    override fun getFontSize(): Flow<Float> =
        localDataSource.getFontSize()

    override suspend fun setFontSize(size: Float) =
        localDataSource.setFontSize(size)

    override fun getReadingTheme(): Flow<String> =
        localDataSource.getReadingTheme()

    override suspend fun setReadingTheme(theme: String) =
        localDataSource.setReadingTheme(theme)

    override fun isDarkMode(): Flow<Boolean> =
        localDataSource.isDarkMode()

    override suspend fun setDarkMode(enabled: Boolean) =
        localDataSource.setDarkMode(enabled)

    // ── Notifications ─────────────────────────────────────────
    override fun getNotificationsEnabled(): Flow<Boolean> =
        localDataSource.isNotificationsEnabled()

    override suspend fun setNotificationsEnabled(enabled: Boolean) =
        localDataSource.setNotificationsEnabled(enabled)

    override fun getNotificationHour(): Flow<Int> =
        localDataSource.getNotificationHour()

    override suspend fun setNotificationHour(hour: Int) =
        localDataSource.setNotificationHour(hour)

    override fun getNotificationMinute(): Flow<Int> =
        localDataSource.getNotificationMinute()

    override suspend fun setNotificationMinute(minute: Int) =
        localDataSource.setNotificationMinute(minute)

    // ── Streak ────────────────────────────────────────────────
    override suspend fun updateStreak(): Int =
        localDataSource.updateStreak()

    override fun getStreak(): Flow<Int> =
        localDataSource.getStreak()

    // ── Favorites ────────────────────────────────────────────
    override suspend fun toggleFavorite(verseId: String): Boolean =
        localDataSource.toggleFavorite(verseId)

    override fun getFavorites(): Flow<Set<String>> =
        localDataSource.getFavorites()

    override suspend fun isFavorite(verseId: String): Boolean =
        localDataSource.isFavorite(verseId)

    // ── Notes ─────────────────────────────────────────────────
    override suspend fun saveNote(verseId: String, note: String) =
        localDataSource.saveNote(verseId, note)

    override fun getNote(verseId: String): Flow<String> =
        localDataSource.getNote(verseId)
}