package com.ayodele.caker.domain


class GetCakesUseCase(
    private val cakeRepository: CakeRepository
) {
    suspend operator fun invoke(): Result<List<Cake>>{
        return cakeRepository.getCakes()
            .map { result ->
                result
                    .distinctBy { it.title }
                    .sortedBy { it.title }
            }
    }
}