package com.example.jesusquoteapp1.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.example.jesusquoteapp1.presentation.theme.*

@Composable
fun SpiritualGradientBackground(
    isEvening: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val gradient = if (isEvening) {
        Brush.linearGradient(
            colors = listOf(EveningGradientStart, EveningGradientEnd),
            start = Offset(0f, 0f),
            end = Offset(1000f, 1000f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(MorningGradientStart, MorningGradientEnd),
            start = Offset(0f, 0f),
            end = Offset(1000f, 1000f)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        content()
    }
}

@Composable
fun FaithGradientBackground(
    content: @Composable BoxScope.() -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(FaithGradientStart, FaithGradientEnd),
        start = Offset(0f, 0f),
        end = Offset(1000f, 1000f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        content()
    }
}