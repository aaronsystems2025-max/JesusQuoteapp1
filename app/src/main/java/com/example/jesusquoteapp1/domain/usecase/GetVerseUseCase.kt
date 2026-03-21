package com.example.jesusquoteapp1.domain.usecase

import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import javax.inject.Inject

class GetVerseUseCase @Inject constructor(
    private val repository: VerseRepository
) {
    // Was calling repository.getRandomVerse() which doesn't exist.
    // getAllVerses() is suspend, so callers must be in a coroutine — correct usage.
    suspend fun getRandomVerse(): Verse =
        repository.getAllVerses().randomOrNull() ?: Verse.EMPTY

    // Was calling non-suspend version — now correctly marked suspend
    suspend fun getVersesByCategory(category: String): List<Verse> =
        repository.getVersesByCategory(category)

    // Was calling non-suspend version — now correctly marked suspend
    suspend fun search(query: String): List<Verse> =
        repository.searchVerses(query)
}