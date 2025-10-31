package com.softcat.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeleteResponseDto(
    val id: String,
    val name: String,
    val deleteDate: Long,
    val role: String
)