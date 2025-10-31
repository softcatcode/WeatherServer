package com.softcat.domain.usecases

import com.softcat.data.database.CityService
import com.softcat.domain.interfaces.SearchRepository

class SearchUseCase(
    private val repository: SearchRepository
) {
    suspend operator fun invoke(service: CityService, query: String): Result<String> {
        val json = repository.searchCity(query).getOrElse { return Result.failure(it) }
        repository.saveCity(service, json)
        return Result.success(json)
    }
}