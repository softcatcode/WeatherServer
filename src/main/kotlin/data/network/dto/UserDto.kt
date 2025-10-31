package com.softcat.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val role: String,
    val email: String,
    val password: String,
    val registerEpoch: Long
)