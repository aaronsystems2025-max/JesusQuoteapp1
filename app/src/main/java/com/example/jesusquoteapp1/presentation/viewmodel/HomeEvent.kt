package com.example.jesusquoteapp1.presentation.viewmodel

import com.example.jesusquoteapp1.data.model.Verse

sealed class HomeEvent {
    data class ToggleFavorite(val verseId: String) : HomeEvent()
    data class ShareVerse(val verse: Verse) : HomeEvent()
    data class ReflectOnVerse(val verse: Verse) : HomeEvent()
    data class SetLanguage(val language: String) : HomeEvent()
    object GetNewVerse : HomeEvent()
    object DismissFeedback : HomeEvent()
    object ToggleDarkMode : HomeEvent()
}