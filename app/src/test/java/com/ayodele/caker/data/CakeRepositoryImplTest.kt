package com.ayodele.caker.data

import com.ayodele.caker.domain.Cake
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CakeRepositoryImplTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    @Test
    fun `maps API fields and preserves response order and duplicate titles`() = runTest {
        val result = fetchCakes { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals(
                "https://raw.githubusercontent.com/Waracle/mobile-coding-test-api/refs/heads/main/cakes",
                request.url.toString()
            )
            respond(
                content = """
                    [
                        {"title":"Lemon","desc":"Tart","image":"lemon.jpg"},
                        {"title":"Carrot","desc":"Spiced","image":"carrot.jpg"},
                        {"title":"Lemon","desc":"Sweet","image":"drizzle.jpg"}
                    ]
                """.trimIndent(),
                headers = headersOf(HttpHeaders.ContentType, "text/plain")
            )
        }

        assertEquals(
            listOf(
                Cake("Lemon", "Tart", "lemon.jpg"),
                Cake("Carrot", "Spiced", "carrot.jpg"),
                Cake("Lemon", "Sweet", "drizzle.jpg")
            ),
            result.getOrThrow()
        )
    }

    @Test
    fun `returns an empty list for an empty array`() = runTest {
        val result = fetchCakes { respond("[]", headers = jsonHeaders) }

        assertEquals(emptyList<Cake>(), result.getOrThrow())
    }

    @Test
    fun `returns a decoding failure for malformed JSON`() = runTest {
        val result = fetchCakes { respond("[{", headers = jsonHeaders) }

        assertTrue(result.exceptionOrNull() is JsonConvertException)
    }

    @Test
    fun `rejects a server error even when the body is a valid array`() = runTest {
        val result = fetchCakes { respond("[]", HttpStatusCode.InternalServerError, jsonHeaders) }

        assertTrue(result.exceptionOrNull() is ServerResponseException)
    }

    @Test
    fun `returns a failure when the network is unavailable`() = runTest {
        val result = fetchCakes { throw IOException("Offline") }

        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `propagates cancellation to the caller`() = runTest {
        try {
            fetchCakes { throw CancellationException("Cancelled") }
            org.junit.Assert.fail("Expected cancellation to propagate")
        } catch (_: CancellationException) {
            // Expected.
        }
    }

    private suspend fun fetchCakes(handler: MockRequestHandler): Result<List<Cake>> =
        HttpClient(MockEngine) {
            install(ContentNegotiation) {
                json()
                json(contentType = ContentType.Text.Plain)
            }
            expectSuccess = true
            engine { addHandler(handler) }
        }.use { client ->
            CakeRepositoryImpl(client).getCakes()
        }
}
