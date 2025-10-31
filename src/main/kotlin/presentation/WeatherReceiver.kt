package com.softcat.presentation

import com.google.gson.Gson
import com.softcat.data.network.dto.ErrorDetails
import com.softcat.data.network.dto.ErrorResponseDto
import com.softcat.domain.usecases.WeatherUseCase
import io.ktor.http.HttpStatusCode

class WeatherReceiver(
    private val weatherUseCase: WeatherUseCase,
    private val gson: Gson
) {
    suspend fun getConditions(userId: String?): Pair<HttpStatusCode, String> {
        if (userId == null) {
            return HttpStatusCode.Unauthorized to errorJson(401)
        } else {
            weatherUseCase.getWeatherTypes().onSuccess {
                return HttpStatusCode.OK to it
            }.onFailure {
                return HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
            return HttpStatusCode.InternalServerError to SERVER_ERROR
        }
    }

    suspend fun getForecast(
        userId: String?,
        cityId: String?,
        startEpoch: String?,
        endEpoch: String?
    ): Pair<HttpStatusCode, String> {
        val start = startEpoch?.toLongOrNull() ?: -1L
        val end = endEpoch?.toLongOrNull() ?: -1L
        val cityId: Int? = cityId?.toIntOrNull()
        if (userId == null) {
            return HttpStatusCode.Unauthorized to errorJson(401)
        } else if (start < 0 || end != -1L && (end < 0 || start > end)) {
            return HttpStatusCode.BadRequest to errorJson(400)
        } else if (cityId == null || cityId <= 0) {
            return HttpStatusCode.BadRequest to errorJson(404)
        } else {
            weatherUseCase.getForecast(cityId, start, end).onSuccess {
                return HttpStatusCode.OK to it
            }.onFailure {
                return HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
            return HttpStatusCode.InternalServerError to SERVER_ERROR
        }
    }

    suspend fun getHourlyWeather(userId: String?, cityId: String?): Pair<HttpStatusCode, String> {
        val cityId: Int? = cityId?.toIntOrNull()
        if (userId == null) {
            return HttpStatusCode.Unauthorized to errorJson(401)
        } else if (cityId == null || cityId <= 0) {
            return HttpStatusCode.BadRequest to errorJson(404)
        } else {
            weatherUseCase.getHourlyWeather(cityId).onSuccess {
                return HttpStatusCode.OK to it
            }.onFailure {
                return HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
            return HttpStatusCode.InternalServerError to SERVER_ERROR
        }
    }

    private fun errorJson(code: Int): String {
        val msg = when (code) {
            400 -> INVALID_DATE_FORMAT
            401 -> INVALID_ID_MSG
            404 -> INVALID_CITY_ID
            else -> DEFAULT_ERROR
        }
        val response = ErrorResponseDto(
            error = ErrorDetails(
                code = code,
                message = msg
            )
        )
        return gson.toJson(response)
    }

    companion object {
        private const val INVALID_ID_MSG = "User id is invalid. Unauthorized user."
        private const val INVALID_DATE_FORMAT = "Date bounds are invalid: absent, under zero or start > end."
        private const val INVALID_CITY_ID = "City id is absent or invalid. It should be an integer > 0."
        private const val DEFAULT_ERROR = "Something went wrong."
        private const val SERVER_ERROR = "Internal server error."
    }
}