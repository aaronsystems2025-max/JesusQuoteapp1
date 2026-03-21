package com.example.jesusquoteapp1.domain.usecase


import com.example.jesusquoteapp1.data.model.BibleBook
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import javax.inject.Inject

class GetBooksUseCase @Inject constructor(
    private val repository: VerseRepository
) {
    suspend operator fun invoke(): List<BibleBook> = repository.getBooks()
}