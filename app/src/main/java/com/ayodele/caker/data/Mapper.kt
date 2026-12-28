package com.ayodele.caker.data

import com.ayodele.caker.domain.Cake

fun CakeDto.toDomain() = Cake(
    title = title,
    description = desc,
    image = image
)