package com.example.jesusquoteapp1.domain.usecase

import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import javax.inject.Inject

class GetChapterUseCase @Inject constructor(
    private val repository: VerseRepository
) {
    suspend operator fun invoke(bookName: String, chapter: Int): List<Verse> =
        repository.getVersesForChapter(bookName, chapter)
}