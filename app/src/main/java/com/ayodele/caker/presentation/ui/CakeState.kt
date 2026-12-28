package com.ayodele.caker.presentation.ui

import com.ayodele.caker.domain.Cake

data class CakeState(
    val cakes: List<Cake> = emptyList(),
    val isLoading: Boolean = false,
    val loadFailed: Boolean = false
)

sealed interface CakeIntent {
    data object Load: CakeIntent
}