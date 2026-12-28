package com.ayodele.caker.presentation.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ayodele.caker.domain.Cake
import com.ayodele.caker.domain.CakeRepository
import com.ayodele.caker.domain.GetCakesUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CakeViewModelTest {
    private val lemon = Cake("Lemon", "Tart", "lemon.jpg")
    private val carrot = Cake("Carrot", "Spiced", "carrot.jpg")
    private val repository = FakeRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads sorted unique cakes on creation`() = runTest {
        repository.result = Result.success(listOf(lemon, carrot, lemon))
        val model = CakeViewModel(GetCakesUseCase(repository))
        assertEquals(CakeState(isLoading = true), model.state.value)

        runCurrent()

        assertEquals(CakeState(listOf(carrot, lemon)), model.state.value)
    }

    @Test
    fun `ignores additional loads while the repository request is pending`() = runTest {
        val response = CompletableDeferred<Result<List<Cake>>>()
        repository.pending = response
        val model = CakeViewModel(GetCakesUseCase(repository))
        runCurrent()

        model.onIntent(CakeIntent.Load)
        runCurrent()
        assertEquals(1, repository.requests)
        assertEquals(CakeState(isLoading = true), model.state.value)

        response.complete(Result.success(listOf(lemon)))
        runCurrent()
        assertEquals(CakeState(cakes = listOf(lemon)), model.state.value)
    }

    @Test
    fun `clearing the ViewModel cancels the pending request`() = runTest {
        repository.pending = CompletableDeferred()
        val store = ViewModelStore()
        val factory = viewModelFactory {
            initializer { CakeViewModel(GetCakesUseCase(repository)) }
        }
        ViewModelProvider.create(store, factory)[CakeViewModel::class]
        runCurrent()
        assertEquals(1, repository.requests)

        store.clear()
        runCurrent()
        assertTrue(repository.cancelled)
    }

    @Test
    fun `clicking a cake selects its details without reloading the list`() = runTest {
        repository.result = Result.success(listOf(carrot, lemon))
        val model = CakeViewModel(GetCakesUseCase(repository))
        runCurrent()

        model.onIntent(CakeIntent.CakeClicked(lemon))
        runCurrent()

        assertEquals(CakeState(cakes = listOf(carrot, lemon), selectedCake = lemon), model.state.value)
        assertEquals(1, repository.requests)
    }

    @Test
    fun `dismissing details clears only the selection after a failed refresh`() = runTest {
        repository.result = Result.success(listOf(lemon))
        val model = CakeViewModel(GetCakesUseCase(repository))
        runCurrent()
        repository.result = Result.failure(IOException())
        model.onIntent(CakeIntent.Load)
        runCurrent()
        val failedRefresh = CakeState(cakes = listOf(lemon), loadFailed = true)
        model.onIntent(CakeIntent.CakeClicked(lemon))
        assertEquals(failedRefresh.copy(selectedCake = lemon), model.state.value)

        model.onIntent(CakeIntent.DismissDialog)
        runCurrent()

        assertEquals(failedRefresh, model.state.value)
        assertEquals(2, repository.requests)
    }

    @Test
    fun `empty refresh clears previously loaded cakes`() = runTest {
        repository.result = Result.success(listOf(lemon))
        val model = CakeViewModel(GetCakesUseCase(repository))
        runCurrent()
        assertEquals(listOf(lemon), model.state.value.cakes)

        repository.result = Result.success(emptyList())
        model.onIntent(CakeIntent.Load)
        runCurrent()

        assertEquals(CakeState(), model.state.value)
    }

    @Test
    fun `retry succeeds after repeated failures`() = runTest {
        repository.result = Result.failure(IOException())
        val model = CakeViewModel(GetCakesUseCase(repository))
        runCurrent()
        assertEquals(CakeState(loadFailed = true), model.state.value)

        model.onIntent(CakeIntent.Load)
        runCurrent()
        assertEquals(CakeState(loadFailed = true), model.state.value)

        repository.result = Result.success(listOf(carrot))
        model.onIntent(CakeIntent.Load)
        runCurrent()
        assertEquals(3, repository.requests)
        assertEquals(CakeState(cakes = listOf(carrot)), model.state.value)
    }

    @Test
    fun `retry after a failed load can return an empty list`() = runTest {
        repository.result = Result.failure(IOException())
        val model = CakeViewModel(GetCakesUseCase(repository))
        runCurrent()
        assertEquals(CakeState(loadFailed = true), model.state.value)

        repository.result = Result.success(emptyList())
        model.onIntent(CakeIntent.Load)
        assertEquals(CakeState(isLoading = true), model.state.value)
        runCurrent()
        assertEquals(CakeState(), model.state.value)
    }

    @Test
    fun `keeps cakes during a failed refresh and replaces them on success`() = runTest {
        repository.result = Result.success(listOf(lemon))
        val model = CakeViewModel(GetCakesUseCase(repository))
        runCurrent()

        repository.result = Result.failure(IOException())
        model.onIntent(CakeIntent.Load)
        assertEquals(CakeState(listOf(lemon), isLoading = true), model.state.value)
        runCurrent()
        assertEquals(CakeState(listOf(lemon), loadFailed = true), model.state.value)

        repository.result = Result.success(listOf(carrot))
        model.onIntent(CakeIntent.Load)
        runCurrent()
        assertEquals(CakeState(listOf(carrot)), model.state.value)
    }

    private class FakeRepository : CakeRepository {
        var result: Result<List<Cake>> = Result.success(emptyList())
        var pending: CompletableDeferred<Result<List<Cake>>>? = null
        var requests = 0
        var cancelled = false

        override suspend fun getCakes(): Result<List<Cake>> {
            requests++
            return try {
                pending?.await() ?: result
            } catch (e: kotlinx.coroutines.CancellationException) {
                cancelled = true
                throw e
            }
        }
    }
}
