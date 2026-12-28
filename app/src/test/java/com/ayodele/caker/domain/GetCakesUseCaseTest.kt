package com.ayodele.caker.domain

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class GetCakesUseCaseTest {
    private val lemon = Cake("Lemon", "Lemon sponge", "lemon.jpg")
    private val carrot = Cake("Carrot", "Spiced carrot cake", "carrot.jpg")

    @Test
    fun `sorts cakes by title in ascending order`() = runTest {
        val useCase = useCaseReturning(Result.success(listOf(lemon, carrot)))

        assertEquals(listOf(carrot, lemon), useCase().getOrThrow())
    }

    @Test
    fun `keeps the first cake when titles match`() = runTest {
        val otherLemon = Cake("Lemon", "Lemon drizzle", "drizzle.jpg")
        val useCase = useCaseReturning(Result.success(listOf(lemon, carrot, otherLemon)))

        assertEquals(listOf(carrot, lemon), useCase().getOrThrow())
    }

    @Test
    fun `returns an empty list when there are no cakes`() = runTest {
        val useCase = useCaseReturning(Result.success(emptyList()))

        assertEquals(emptyList<Cake>(), useCase().getOrThrow())
    }

    @Test
    fun `preserves the repository failure`() = runTest {
        val error = IllegalStateException("Failed to load cakes")
        val useCase = useCaseReturning(Result.failure(error))

        assertSame(error, useCase().exceptionOrNull())
    }

    private fun useCaseReturning(result: Result<List<Cake>>) =
        GetCakesUseCase(object : CakeRepository {
            override suspend fun getCakes() = result
        })
}
