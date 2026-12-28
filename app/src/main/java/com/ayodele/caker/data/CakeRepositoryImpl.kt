package com.ayodele.caker.data

import com.ayodele.caker.domain.Cake
import com.ayodele.caker.domain.CakeRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException

private const val URL = "https://raw.githubusercontent.com/Waracle/mobile-coding-test-api/refs/heads/main/cakes"

class CakeRepositoryImpl(
    private val client: HttpClient
): CakeRepository {
    override suspend fun getCakes(): Result<List<Cake>> {
        return try {
            val cakes = client.get(URL).body<List<CakeDto>>()
            Result.success(cakes.map { it.toDomain() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
