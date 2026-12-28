package com.ayodele.caker.presentation.ui

import com.ayodele.caker.domain.Cake
import com.ayodele.caker.domain.CakeRepository
import com.ayodele.caker.domain.GetCakesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
    fun `loads sorted unique cakes on creation and ignores overlapping refreshes`() = runTest {
        repository.result = Result.success(listOf(lemon, carrot, lemon))
        val model = CakeViewModel(GetCakesUseCase(repository))
        assertEquals(CakeState(isLoading = true), model.state.value)

        model.onIntent(CakeIntent.Load)
        runCurrent()

        assertEquals(1, repository.requests)
        assertEquals(CakeState(listOf(carrot, lemon)), model.state.value)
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
        var requests = 0

        override suspend fun getCakes(): Result<List<Cake>> {
            requests++
            return result
        }
    }
}
