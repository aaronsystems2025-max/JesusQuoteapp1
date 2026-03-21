package com.example.jesusquoteapp1.data.datasource

import android.content.Context
import com.example.jesusquoteapp1.data.model.BibleBook
import com.example.jesusquoteapp1.data.model.Testament
import com.example.jesusquoteapp1.data.model.Verse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton  // ← CRITICAL: Singleton ensures JSON is only parsed ONCE for the whole app lifetime
class BibleJsonDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // ── In-memory cache ───────────────────────────────────────
    // Parsed once on first access, reused forever.
    // All public methods call ensureLoaded() before using this.
    private var cachedVerses: List<Verse>? = null

    /**
     * Parses bible_full.json from assets exactly once.
     * Subsequent calls return instantly from cache.
     *
     * ROOT CAUSE FIX: Without this cache, every call to getBooks(),
     * getVersesForChapter(), etc. re-parsed the entire 31k-verse JSON
     * on the calling coroutine, causing ANRs and empty results.
     */
    private suspend fun ensureLoaded(): List<Verse> {
        cachedVerses?.let { return it }
        return withContext(Dispatchers.IO) {
            val json = context.assets.open("bible_full.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val array = JSONArray(json)
            val result = ArrayList<Verse>(array.length())
            for (i in 0 until array.length()) {
                runCatching {
                    val obj = array.getJSONObject(i)
                    result.add(
                        Verse(
                            id        = obj.getString("id"),
                            textEn    = obj.getString("en"),
                            textTa    = obj.optString("ta", ""),
                            textHi    = obj.optString("hi", ""),
                            reference = obj.getString("reference"),
                            book      = obj.optString("book", ""),
                            chapter   = obj.optInt("chapter", 0),
                            verse     = obj.optInt("verse", 0),
                            category  = obj.optString("category", ""),
                            isMorning = obj.optBoolean("isMorning", true),
                            mood      = buildList {
                                val moodArr = obj.optJSONArray("mood")
                                if (moodArr != null) {
                                    for (j in 0 until moodArr.length())
                                        add(moodArr.getString(j))
                                }
                            }
                        )
                    )
                }
            }
            cachedVerses = result
            result
        }
    }

    // ── Public API ────────────────────────────────────────────

    suspend fun loadVerses(): List<Verse> = ensureLoaded()

    suspend fun getRandomVerse(): Verse =
        ensureLoaded().filter { it.mood.isNotEmpty() }.randomOrNull()
            ?: ensureLoaded().random()

    /**
     * Returns all 66 books in canonical Bible order, with chapter counts.
     * FIX: Previously this returned empty because it was called before
     * ensureLoaded() populated cachedVerses.
     */
    suspend fun getBooks(): List<BibleBook> {
        val verses = ensureLoaded()
        // Group by book preserving insertion order (canonical Bible order from JSON)
        val bookMap = LinkedHashMap<String, Int>()
        for (v in verses) {
            if (v.book.isNotBlank()) {
                val current = bookMap[v.book] ?: 0
                if (v.chapter > current) bookMap[v.book] = v.chapter
            }
        }
        // Old Testament = first 39 books, New Testament = the rest
        val bookNames = bookMap.keys.toList()
        return bookNames.mapIndexed { index, name ->
            BibleBook(
                name         = name,
                chapterCount = bookMap[name] ?: 1,
                testament    = if (index < 39) Testament.OLD else Testament.NEW
            )
        }
    }

    /**
     * FIX: Returns the highest chapter number found for the book,
     * not just a count — handles non-sequential chapter numbers safely.
     */
    suspend fun getChapterCount(bookName: String): Int {
        val verses = ensureLoaded()
        return verses.filter { it.book == bookName }
            .maxOfOrNull { it.chapter } ?: 1
    }

    /**
     * FIX: Previously this could return empty if JSON wasn't loaded yet.
     * Now ensureLoaded() guarantees data is available.
     */
    suspend fun getVersesForChapter(bookName: String, chapter: Int): List<Verse> =
        ensureLoaded()
            .filter { it.book == bookName && it.chapter == chapter }
            .sortedBy { it.verse }

    suspend fun getVerse(bookName: String, chapter: Int, verseNum: Int): Verse? =
        ensureLoaded().find { it.book == bookName && it.chapter == chapter && it.verse == verseNum }

    suspend fun getVerseById(id: String): Verse? =
        ensureLoaded().find { it.id == id }

    suspend fun getVersesByCategory(category: String): List<Verse> =
        ensureLoaded().filter { it.category.equals(category, ignoreCase = true) }

    suspend fun getMorningVerses(): List<Verse> =
        ensureLoaded().filter { it.isMorning && it.mood.isNotEmpty() }

    suspend fun getEveningVerses(): List<Verse> =
        ensureLoaded().filter { !it.isMorning && it.mood.isNotEmpty() }

    suspend fun searchVerses(query: String): List<Verse> {
        if (query.length < 2) return emptyList()
        val q = query.lowercase().trim()
        return ensureLoaded().filter { verse ->
            q in verse.textEn.lowercase() ||
                    q in verse.reference.lowercase() ||
                    q in verse.book.lowercase()
        }.take(200)  // cap to avoid UI lag
    }
}