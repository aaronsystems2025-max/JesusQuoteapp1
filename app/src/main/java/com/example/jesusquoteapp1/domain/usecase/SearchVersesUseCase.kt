

package com.example.jesusquoteapp1.domain.usecase

import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import javax.inject.Inject

class SearchVersesUseCase @Inject constructor(
    private val repository: VerseRepository
) {
    suspend operator fun invoke(query: String): List<Verse> =
        repository.searchVerses(query)
}