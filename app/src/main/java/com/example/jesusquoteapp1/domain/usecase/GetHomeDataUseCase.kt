package com.example.jesusquoteapp1.domain.usecase

import com.example.jesusquoteapp1.data.model.Verse
import com.example.jesusquoteapp1.domain.repository.VerseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalTime
import javax.inject.Inject

data class HomeData(
    val currentVerse: Verse = Verse.EMPTY,
    val favorites: Set<String> = emptySet(),
    val streak: Int = 0,
    val isDarkMode: Boolean = false,
    val language: String = "en",
    val isEvening: Boolean = false
)

class GetHomeDataUseCase @Inject constructor(
    private val repository: VerseRepository
) {
    // Returns a Flow that combines all live preferences.
    // The verse itself is loaded separately (suspend) — see HomeViewModel.
    fun execute(): Flow<HomeData> = combine(
        repository.getFavorites(),       // was getFavoritesFlow()
        repository.getStreak(),          // was getStreakFlow()
        repository.isDarkMode(),         // was isDarkModeFlow()
        repository.getLanguage()         // was getLanguageFlow()
    ) { favorites, streak, isDarkMode, language ->
        HomeData(
            favorites = favorites,
            streak = streak,
            isDarkMode = isDarkMode,
            language = language,
            isEvening = LocalTime.now().hour >= 18
        )
    }
}