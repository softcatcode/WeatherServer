package com.softcat.data.implementations

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.softcat.data.database.CityService
import com.softcat.data.network.ApiUrlProvider
import com.softcat.data.network.dto.CityDto
import com.softcat.data.network.toEntity
import com.softcat.data.network.toListEntity
import com.softcat.domain.interfaces.SearchRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.withCharset

class SearchRepositoryImpl(
    private val client: HttpClient,
    private val apiUrlProvider: ApiUrlProvider
): SearchRepository {

    override suspend fun searchCity(query: String): Result<String> {
        val url = apiUrlProvider.getSearchCityUrl(query)
        return try {
            val response = client.get(url)
            Result.success(response.body())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveCity(service: CityService, json: String): Result<Unit> {
        return try {
            val cityList = unpackCitiesJson(json)
            cityList.toListEntity().forEach { service.create(it) }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveCity(service: CityService, id: Int): Result<Unit> {
        val url = apiUrlProvider.getSearchCityUrl("id:$id")
        return try {
            val response = client.get(url)
            val jsonArray: String = response.body()
            val city = unpackCitiesJson(jsonArray).first { it.id == id }
            service.create(city.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isSaved(service: CityService, id: Int): Boolean {
        return service.saved(id)
    }

    private fun unpackCitiesJson(json: String): List<CityDto> {
        val listType = object : TypeToken<List<CityDto>>() {}.type
        val cityList: List<CityDto> = Gson().fromJson(json, listType)
        return cityList
    }
}