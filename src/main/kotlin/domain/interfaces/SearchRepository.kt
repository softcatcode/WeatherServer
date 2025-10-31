package com.softcat.domain.interfaces

import com.softcat.data.database.CityService

interface SearchRepository {
    suspend fun searchCity(query: String): Result<String>

    suspend fun saveCity(service: CityService, json: String): Result<Unit>

    suspend fun saveCity(service: CityService, id: Int): Result<Unit>

    suspend fun isSaved(service: CityService, id: Int): Boolean
}