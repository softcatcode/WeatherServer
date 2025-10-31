package com.softcat.data.implementations

import com.softcat.data.database.UserService
import com.softcat.domain.entities.User
import com.softcat.domain.interfaces.UserRepository
import java.util.Calendar
import kotlin.random.Random

class UserRepositoryImpl: UserRepository {
    override suspend fun logIn(
        service: UserService,
        name: String,
        password: String
    ): Result<User> {
        return try {
            Result.success(service.logIn(name, password))
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun register(
        service: UserService,
        name: String,
        email: String,
        password: String
    ): Result<User> {
        val id = generateUserId()
        val user = User(
            id = id,
            name = name,
            email = email,
            password = password,
            role = User.Role.Regular,
            registerEpoch = Calendar.getInstance().timeInMillis / 1000L
        )
        return try {
            service.create(user)
            Result.success(user)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun delete(service: UserService, id: String): Result<User> {
        return try {
            Result.success(service.delete(id))
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    override suspend fun update(
        service: UserService,
        id: String,
        name: String?,
        email: String?,
        password: String?
    ): Result<User> {
        return try {
            Result.success(service.update(id, name, email, password))
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    private fun generateUserId(): String {
        val sb = StringBuilder()
        repeat(20) {
            val c = Random.nextInt(0, 26) + 'a'.code
            sb.append(c.toChar())
        }
        return sb.toString()
    }
}