package com.softcat.domain.usecases

import com.softcat.data.database.UserService
import com.softcat.domain.entities.User
import com.softcat.domain.interfaces.UserRepository

class UserUseCase(
    private val repository: UserRepository
) {
    suspend fun logIn(service: UserService, name: String, password: String): Result<User> {
        return repository.logIn(service, name, password)
    }
    
    suspend fun register(
        service: UserService,
        name: String,
        email: String,
        password: String
    ): Result<User> {
        return repository.register(service, name, email, password)
    }

    suspend fun deleteUser(service: UserService, id: String): Result<User> {
        return repository.delete(service, id)
    }

    suspend fun update(
        service: UserService,
        id: String,
        name: String?,
        email: String?,
        password: String?
    ): Result<User> {
        return repository.update(service, id, name, email, password)
    }
}