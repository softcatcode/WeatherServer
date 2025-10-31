package com.softcat.presentation

import com.softcat.data.database.CityService
import com.softcat.domain.usecases.SearchUseCase
import io.ktor.http.HttpStatusCode

class CitiesReceiver(
    private val searchUseCase: SearchUseCase
) {

    suspend fun search(service: CityService, id: String?, query: String?): Pair<HttpStatusCode, String> {
        if (id.isNullOrEmpty()) {
            return HttpStatusCode.BadRequest to INVALID_USER_ID
        } else if (query == null) {
            return HttpStatusCode.BadRequest to INVALID_QUERY
        } else {
            searchUseCase(service, query).onSuccess {
                return HttpStatusCode.OK to it
            }.onFailure {
                return HttpStatusCode.InternalServerError to (it.message ?: SERVER_ERROR)
            }
            return HttpStatusCode.InternalServerError to SERVER_ERROR
        }
    }

    companion object {
        private const val INVALID_USER_ID = "User id is invalid. Absent, empty or not authorized."
        private const val INVALID_QUERY = "Query is absent."
        private const val SERVER_ERROR = "Internal server error."
    }
}