package com.ayodele.caker.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayodele.caker.domain.Cake
import com.ayodele.caker.domain.GetCakesUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds


class CakeViewModel(private val getCakes: GetCakesUseCase) : ViewModel() {
    val state: StateFlow<CakeState> field = MutableStateFlow(CakeState())

    init {
        onIntent(CakeIntent.Load)
    }

    fun onIntent(cakeIntent: CakeIntent) {
       when(cakeIntent){
           CakeIntent.Load -> loadData()
           is CakeIntent.CakeClicked -> selectCake(cake = cakeIntent.cake)
           CakeIntent.DismissDialog -> selectCake(cake = null)
       }
    }
    private fun selectCake(cake: Cake?) {
        state.update { it.copy(selectedCake = cake) }
    }
    private fun loadData(){
        if (state.value.isLoading) return
        state.update { it.copy(isLoading = true, loadFailed = false) }
        viewModelScope.launch {
            state.value = getCakes().fold(
                onSuccess = { CakeState(cakes = it) },
                onFailure = { state.value.copy(loadFailed = true, isLoading = false) }
            )
        }
    }
}
