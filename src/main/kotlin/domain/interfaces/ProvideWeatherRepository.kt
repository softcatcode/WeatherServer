package com.softcat.domain.interfaces

interface ProvideWeatherRepository {
    suspend fun getForecastJson(cityId: Int, startEpoch: Long, endEpoch: Long): Result<String>

    suspend fun getHourlyWeatherJson(cityId: Int): Result<String>

    suspend fun getWeatherTypes(): Result<String>
}