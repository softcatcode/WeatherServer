package com.softcat.domain.interfaces

import com.softcat.data.database.CityService
import com.softcat.domain.entities.City

interface FavouritesRepository {
    suspend fun getFavourites(service: CityService, userId: String): Result<List<City>>

    suspend fun addToFavourites(service: CityService, userId: String, cityId: Int): Result<Unit>

    suspend fun removeFromFavourites(service: CityService, userId: String, cityId: Int): Result<Unit>
}