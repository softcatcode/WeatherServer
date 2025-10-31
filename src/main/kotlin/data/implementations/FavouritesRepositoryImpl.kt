package com.softcat.data.implementations

import com.softcat.data.database.CityService
import com.softcat.data.exceptions.data.exceptions.CityNotFoundException
import com.softcat.domain.entities.City
import com.softcat.domain.interfaces.FavouritesRepository

class FavouritesRepositoryImpl: FavouritesRepository {
    override suspend fun getFavourites(
        service: CityService,
        userId: String
    ): Result<List<City>> {
        return try {
            Result.success(service.getFavourites(userId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addToFavourites(
        service: CityService,
        userId: String,
        cityId: Int
    ): Result<Unit> {
        return try {
            Result.success(service.addToFavourites(userId, cityId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeFromFavourites(
        service: CityService,
        userId: String,
        cityId: Int
    ): Result<Unit> {
        return try {
            if (!service.saved(cityId))
                Result.failure(CityNotFoundException(cityId))
            else
                Result.success(service.removeFromFavourites(userId, cityId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}