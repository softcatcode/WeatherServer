package com.softcat.domain.usecases

import com.softcat.data.database.CityService
import com.softcat.domain.entities.City
import com.softcat.domain.interfaces.FavouritesRepository
import com.softcat.domain.interfaces.SearchRepository

class FavouriteUseCase(
    private val favouriteRep: FavouritesRepository,
    private val searchRep: SearchRepository
) {
    suspend fun add(service: CityService, userId: String, cityId: Int): Result<Unit> {
        if (!searchRep.isSaved(service, cityId)) {
            searchRep.saveCity(service, cityId).onFailure {
                return Result.failure(it)
            }
        }
        return favouriteRep.addToFavourites(service, userId, cityId)
    }

    suspend fun remove(service: CityService, userId: String, cityId: Int): Result<Unit> {
        return favouriteRep.removeFromFavourites(service, userId, cityId)
    }

    suspend fun get(service: CityService, userId: String): Result<List<City>> {
        return favouriteRep.getFavourites(service, userId)
    }
}