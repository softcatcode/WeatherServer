package com.softcat.domain.usecases

import com.softcat.domain.interfaces.ProvideWeatherRepository

class WeatherUseCase(
    private val repository: ProvideWeatherRepository,
) {
    suspend fun getHourlyWeather(cityId: Int): Result<String> {
        return repository.getHourlyWeatherJson(cityId)
    }

    suspend fun getForecast(cityId: Int, startEpoch: Long, endEpoch: Long): Result<String> {
        return repository.getForecastJson(cityId, startEpoch, endEpoch)
    }

    suspend fun getWeatherTypes(): Result<String> {
        return repository.getWeatherTypes()
    }
}