package com.ayodele.caker.domain

interface CakeRepository {
    suspend fun getCakes(): Result<List<Cake>>
}