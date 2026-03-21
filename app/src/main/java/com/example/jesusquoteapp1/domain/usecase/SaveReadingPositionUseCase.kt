package com.example.jesusquoteapp1.domain.usecase



import com.example.jesusquoteapp1.domain.repository.VerseRepository
import javax.inject.Inject

class SaveReadingPositionUseCase @Inject constructor(
    private val repository: VerseRepository
) {
    suspend operator fun invoke(book: String, chapter: Int) =
        repository.saveReadingPosition(book, chapter)
}