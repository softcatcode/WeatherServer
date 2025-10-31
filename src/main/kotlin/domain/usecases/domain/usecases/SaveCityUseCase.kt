package com.softcat.domain.usecases.domain.usecases

import com.softcat.data.database.CityService
import com.softcat.domain.interfaces.SearchRepository

class SaveCityUseCase(
    private val repository: SearchRepository
) {
    suspend operator fun invoke(service: CityService, json: String) {
        repository.saveCity(service, json)
    }
}