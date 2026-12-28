package com.ayodele.caker.data

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json

internal fun HttpClientConfig<*>.configureCakeApi() {
    expectSuccess = true
    install(ContentNegotiation) {
        json(contentType = ContentType.Text.Plain)
    }
}
