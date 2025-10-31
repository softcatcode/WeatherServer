package com.softcat.data.implementations

import com.softcat.data.network.ApiUrlProvider
import com.softcat.domain.interfaces.ProvideWeatherRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class ProvideWeatherRepositoryImpl(
    private val client: HttpClient,
    private val apiUrlProvider: ApiUrlProvider
): ProvideWeatherRepository {

    override suspend fun getForecastJson(
        cityId: Int,
        startEpoch: Long,
        endEpoch: Long
    ): Result<String> {
        val url = apiUrlProvider.getForecastUrl(cityId, startEpoch, endEpoch)
        return makeRequest(url)
    }

    override suspend fun getHourlyWeatherJson(cityId: Int): Result<String> {
        val url = apiUrlProvider.getHourlyWeather(cityId)
        return makeRequest(url)
    }

    override suspend fun getWeatherTypes(): Result<String> {
        val url = apiUrlProvider.getWeatherTypesUrl()
        return makeRequest(url)
    }

    private suspend fun makeRequest(url: String): Result<String> {
        return try {
            val response = client.get(url)
            Result.success(response.body())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}