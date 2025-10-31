package com.softcat.domain.interfaces

import com.softcat.data.database.UserService
import com.softcat.domain.entities.User

interface UserRepository {

    suspend fun logIn(service: UserService, name: String, password: String): Result<User>

    suspend fun register(service: UserService, name: String, email: String, password: String): Result<User>

    suspend fun delete(service: UserService, id: String): Result<User>

    suspend fun update(service: UserService, id: String, name: String?, email: String?, password: String?): Result<User>
}