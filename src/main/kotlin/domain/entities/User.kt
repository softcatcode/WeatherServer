package com.softcat.domain.entities

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val role: Role,
    val email: String,
    val password: String,
    val registerEpoch: Long
) {
    enum class Role {
        Regular, Follower, Premium
    }
}