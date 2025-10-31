package com.softcat.presentation

import com.google.gson.Gson
import com.softcat.data.database.CityService
import com.softcat.data.exceptions.LogInFailedException
import com.softcat.data.database.UserService
import com.softcat.data.exceptions.InvalidUserIdException
import com.softcat.data.exceptions.data.exceptions.CityNotFoundException
import com.softcat.data.network.dto.DeleteResponseDto
import com.softcat.data.network.dto.ErrorDetails
import com.softcat.data.network.dto.ErrorResponseDto
import com.softcat.data.network.toDto
import com.softcat.domain.entities.User
import com.softcat.domain.usecases.FavouriteUseCase
import com.softcat.domain.usecases.UserUseCase
import io.ktor.http.HttpStatusCode
import java.util.Calendar

class UsersReceiver(
    private val userUseCase: UserUseCase,
    private val favouritesUseCase: FavouriteUseCase,
    private val gson: Gson
) {

    suspend fun logIn(
        service: UserService,
        name: String?,
        password: String?
    ): Pair<HttpStatusCode, String> {
        if (name.isNullOrEmpty() || password.isNullOrEmpty()) {
            return HttpStatusCode.Unauthorized to errorJson(401, LOG_IN_FAILED)
        } else {
            userUseCase.logIn(service, name, password).onSuccess {
                return HttpStatusCode.OK to gson.toJson(it.toDto())
            }.onFailure {
                if (it is LogInFailedException)
                    return HttpStatusCode.Unauthorized to LOG_IN_FAILED
            }
        }
        return HttpStatusCode.InternalServerError to SERVER_ERROR
    }

    suspend fun register(
        service: UserService,
        name: String?,
        email: String?,
        password: String?
    ): Pair<HttpStatusCode, String> {
        if (name.isNullOrEmpty()) {
            return HttpStatusCode.BadRequest to errorJson(400, INVALID_NAME)
        } else if (email.isNullOrEmpty()) {
            return HttpStatusCode.BadRequest to errorJson(400, INVALID_EMAIL)
        } else if (password.isNullOrEmpty() || password.length < 5) {
            return HttpStatusCode.BadRequest to errorJson(400, INVALID_PASSWORD)
        } else {
            userUseCase.register(service, name, email, password).onSuccess {
                return HttpStatusCode.OK to gson.toJson(it.toDto())
            }
        }
        return HttpStatusCode.InternalServerError to SERVER_ERROR
    }

    suspend fun delete(service: UserService, id: String?): Pair<HttpStatusCode, Any> {
        if (id.isNullOrEmpty()) {
            return HttpStatusCode.BadRequest to errorJson(400, INVALID_NAME)
        } else {
            userUseCase.deleteUser(service, id).onSuccess {
                return HttpStatusCode.OK to deleteResponse(it)
            }
        }
        return HttpStatusCode.Unauthorized to errorJson(401, INVALID_ID)
    }

    suspend fun update(
        service: UserService,
        id: String?,
        name: String?,
        email: String?,
        password: String?
    ): Pair<HttpStatusCode, String> {
        if (id.isNullOrEmpty()) {
            return HttpStatusCode.BadRequest to errorJson(400, INVALID_ID)
        } else {
            userUseCase.update(service, id, name, email, password).onSuccess {
                return HttpStatusCode.OK to gson.toJson(it.toDto())
            }.onFailure {
                return if (it is InvalidUserIdException)
                    HttpStatusCode.BadRequest to INVALID_ID
                else
                    HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
        }
        return HttpStatusCode.InternalServerError to SERVER_ERROR
    }

    suspend fun getFavourites(service: CityService, userId: String?): Pair<HttpStatusCode, String> {
        if (userId.isNullOrEmpty()) {
            return HttpStatusCode.Unauthorized to errorJson(401, INVALID_ID)
        } else {
            favouritesUseCase.get(service, userId).onSuccess {
                return HttpStatusCode.OK to gson.toJson(it)
            }.onFailure {
                return HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
        }
        return HttpStatusCode.InternalServerError to SERVER_ERROR
    }

    suspend fun addToFavourites(service: CityService, userId: String?, cityId: String?): Pair<HttpStatusCode, String> {
        val cityId = cityId?.toIntOrNull()
        if (userId.isNullOrEmpty()) {
            return HttpStatusCode.Unauthorized to errorJson(401, INVALID_ID)
        } else if (cityId == null || cityId <= 0) {
            return HttpStatusCode.Unauthorized to errorJson(404, INVALID_ID)
        } else {
            favouritesUseCase.add(service, userId, cityId).onSuccess {
                return HttpStatusCode.OK to gson.toJson(it)
            }.onFailure {
                return if (it is CityNotFoundException)
                    HttpStatusCode.NotFound to (it.message ?: SERVER_ERROR)
                else
                    HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
        }
        return HttpStatusCode.InternalServerError to SERVER_ERROR
    }

    suspend fun removeFromFavourites(
        service: CityService,
        userId: String?,
        cityId: String?
    ): Pair<HttpStatusCode, String> {
        val cityId = cityId?.toIntOrNull()
        if (userId.isNullOrEmpty()) {
            return HttpStatusCode.Unauthorized to errorJson(401, INVALID_ID)
        } else if (cityId == null || cityId <= 0) {
            return HttpStatusCode.Unauthorized to errorJson(404, INVALID_ID)
        } else {
            favouritesUseCase.remove(service, userId, cityId).onSuccess {
                return HttpStatusCode.OK to gson.toJson(it)
            }.onFailure {
                return if (it is CityNotFoundException)
                    HttpStatusCode.NotFound to (it.message ?: SERVER_ERROR)
                else
                    HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
        }
        return HttpStatusCode.InternalServerError to SERVER_ERROR
    }
    
    private fun errorJson(code: Int, msg: String): String {
        val response = ErrorResponseDto(
            error = ErrorDetails(
                code = code,
                message = msg
            )
        )
        return gson.toJson(response)
    }

    private fun deleteResponse(user: User) = DeleteResponseDto(
        id = user.id,
        name = user.name,
        deleteDate = Calendar.getInstance().timeInMillis / 1000L,
        role = user.role.name,
    )

    companion object {
        private const val LOG_IN_FAILED = "Log in failed. Invalid user name or incorrect password."
        private const val INVALID_ID = "User with this id does not exist."
        private const val INVALID_NAME = "New name value is invalid."
        private const val INVALID_PASSWORD = "New password value is invalid or password length is < 5."
        private const val INVALID_EMAIL = "New email value is invalid."
        private const val SERVER_ERROR = "Internal server error."
    }
}