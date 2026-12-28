package com.ayodele.caker.data

import kotlinx.serialization.Serializable

@Serializable
data class CakeDto(
    val title: String,
    val desc: String,
    val image: String
)
