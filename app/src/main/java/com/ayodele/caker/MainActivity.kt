package com.ayodele.caker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ayodele.caker.data.CakeRepositoryImpl
import com.ayodele.caker.data.configureCakeApi
import com.ayodele.caker.domain.GetCakesUseCase
import com.ayodele.caker.presentation.theme.CakerTheme
import com.ayodele.caker.presentation.ui.CakeListScreen
import com.ayodele.caker.presentation.ui.CakeViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO

class MainActivity : ComponentActivity() {
    private val cakeViewModel by viewModels<CakeViewModel> {
        viewModelFactory {
            initializer {
                val client = HttpClient(CIO) { configureCakeApi() }
                CakeViewModel(GetCakesUseCase(CakeRepositoryImpl(client))).apply {
                    addCloseable(client)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CakerTheme {
                val state by cakeViewModel.state.collectAsStateWithLifecycle()
                CakeListScreen(state = state, onIntent = cakeViewModel::onIntent)
            }
        }
    }
}