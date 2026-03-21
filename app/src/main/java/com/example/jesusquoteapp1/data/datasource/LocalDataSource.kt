package com.example.jesusquoteapp1.data.datasource

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("bible_app_preferences")

@Singleton
class LocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        val DARK_MODE             = booleanPreferencesKey("dark_mode")
        val LANGUAGE              = stringPreferencesKey("language")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ALARM_TIMES           = stringSetPreferencesKey("alarm_times")
        val NOTIF_HOUR            = intPreferencesKey("notif_hour")
        val NOTIF_MINUTE          = intPreferencesKey("notif_minute")
        val FONT_SIZE             = floatPreferencesKey("font_size")
        val READING_THEME         = stringPreferencesKey("reading_theme")
        val STREAK_COUNT          = intPreferencesKey("streak_count")
        val LAST_OPEN_DATE        = stringPreferencesKey("last_open_date")
        val LAST_READ_BOOK        = stringPreferencesKey("last_read_book")
        val LAST_READ_CHAPTER     = intPreferencesKey("last_read_chapter")
        val LAST_VERSE_ID         = stringPreferencesKey("last_verse_id")
        val LAST_VERSE_DATE       = stringPreferencesKey("last_verse_date")
        val FAVORITES             = stringSetPreferencesKey("favorites")

        fun getNoteKey(verseId: String) = stringPreferencesKey("note_$verseId")
    }

    suspend fun setDarkMode(enabled: Boolean) { context.dataStore.edit { it[DARK_MODE] = enabled } }
    fun isDarkMode(): Flow<Boolean> = context.dataStore.data.map { it[DARK_MODE] ?: false }

    suspend fun setLanguage(lang: String) { context.dataStore.edit { it[LANGUAGE] = lang } }
    fun getLanguage(): Flow<String> = context.dataStore.data.map { it[LANGUAGE] ?: "en" }

    suspend fun setNotificationsEnabled(enabled: Boolean) { context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled } }
    fun isNotificationsEnabled(): Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATIONS_ENABLED] ?: true }

    suspend fun setAlarmTimes(times: Set<String>) { context.dataStore.edit { it[ALARM_TIMES] = times } }
    fun getAlarmTimes(): Flow<Set<String>> = context.dataStore.data.map { it[ALARM_TIMES] ?: setOf("08:00") }

    // ── Notification time ─────────────────────────────────────────────────────
    fun getNotificationHour(): Flow<Int> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[NOTIF_HOUR] ?: 8 }

    suspend fun setNotificationHour(hour: Int) {
        context.dataStore.edit { it[NOTIF_HOUR] = hour }
    }

    fun getNotificationMinute(): Flow<Int> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[NOTIF_MINUTE] ?: 0 }

    suspend fun setNotificationMinute(minute: Int) {
        context.dataStore.edit { it[NOTIF_MINUTE] = minute }
    }

    // ── Font / Theme ──────────────────────────────────────────────────────────
    suspend fun setFontSize(size: Float) { context.dataStore.edit { it[FONT_SIZE] = size } }
    fun getFontSize(): Flow<Float> = context.dataStore.data.map { it[FONT_SIZE] ?: 16f }

    suspend fun setReadingTheme(theme: String) { context.dataStore.edit { it[READING_THEME] = theme } }
    fun getReadingTheme(): Flow<String> = context.dataStore.data.map { it[READING_THEME] ?: "default" }

    // ── Streak ────────────────────────────────────────────────────────────────
    suspend fun updateStreak(): Int {
        val today     = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()
        val prefs     = context.dataStore.data.first()
        val lastOpen  = prefs[LAST_OPEN_DATE] ?: ""
        val current   = prefs[STREAK_COUNT] ?: 0
        val newStreak = when {
            lastOpen == today     -> current
            lastOpen == yesterday -> current + 1
            else                  -> 1
        }
        context.dataStore.edit { it[LAST_OPEN_DATE] = today; it[STREAK_COUNT] = newStreak }
        return newStreak
    }
    fun getStreak(): Flow<Int> = context.dataStore.data.map { it[STREAK_COUNT] ?: 0 }

    // ── Reading position ──────────────────────────────────────────────────────
    suspend fun saveReadingPosition(book: String, chapter: Int) {
        context.dataStore.edit { it[LAST_READ_BOOK] = book; it[LAST_READ_CHAPTER] = chapter }
    }
    fun getLastReadBook(): Flow<String>    = context.dataStore.data.map { it[LAST_READ_BOOK] ?: "" }
    fun getLastReadChapter(): Flow<Int>    = context.dataStore.data.map { it[LAST_READ_CHAPTER] ?: 1 }

    // ── Last verse ────────────────────────────────────────────────────────────
    suspend fun saveLastVerse(verseId: String, date: String) {
        context.dataStore.edit { it[LAST_VERSE_ID] = verseId; it[LAST_VERSE_DATE] = date }
    }
    fun getLastVerseId(): Flow<String?>   = context.dataStore.data.map { it[LAST_VERSE_ID] }
    fun getLastVerseDate(): Flow<String?> = context.dataStore.data.map { it[LAST_VERSE_DATE] }

    // ── Favorites ─────────────────────────────────────────────────────────────
    suspend fun toggleFavorite(verseId: String): Boolean {
        val prefs   = context.dataStore.data.first()
        val current = prefs[FAVORITES]?.toMutableSet() ?: mutableSetOf()
        val isFav   = current.contains(verseId)
        if (isFav) current.remove(verseId) else current.add(verseId)
        context.dataStore.edit { it[FAVORITES] = current }
        return !isFav
    }
    fun getFavorites(): Flow<Set<String>>    = context.dataStore.data.map { it[FAVORITES] ?: emptySet() }
    suspend fun isFavorite(verseId: String): Boolean =
        context.dataStore.data.first()[FAVORITES]?.contains(verseId) ?: false

    // ── Notes ─────────────────────────────────────────────────────────────────
    suspend fun saveNote(verseId: String, note: String) { context.dataStore.edit { it[getNoteKey(verseId)] = note } }
    fun getNote(verseId: String): Flow<String> = context.dataStore.data.map { it[getNoteKey(verseId)] ?: "" }
}