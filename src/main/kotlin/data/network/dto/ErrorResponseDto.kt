package com.softcat.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseDto(
    val error: ErrorDetails
)

@Serializable
data class ErrorDetails(
    val code: Int,
    val message: String
)