package com.softcat.domain.entities

data class City(
    val id: Int,
    val name: String,
    val country: String,
    val region: String,
    val latitude: Float,
    val longitude: Float
)