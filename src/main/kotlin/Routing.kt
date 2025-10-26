package com.softcat

import com.softcat.presentation.CitiesReceiver
import com.softcat.presentation.UsersRequestReceiver
import com.softcat.presentation.WeatherReceiver
import io.ktor.server.application.*
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.routing.*

private val usersReceiver = UsersRequestReceiver()
private val weatherReceiver = WeatherReceiver()
private val citiesReceiver = CitiesReceiver()

private const val API_PREFIX = "api/v1/"

fun Application.configureRouting() {
    routing {
        swaggerUI("${API_PREFIX}swaggerUI", "weather_api.yaml")
        usersRooting()
        weatherRooting()
        citiesRouting()
    }
}

fun Routing.usersRooting() {
    get("${API_PREFIX}users") {
        val args = call.request.queryParameters
        val name = args["user_name"]
        val password = args["password"]
        usersReceiver.logIn(name, password)
    }
    post("${API_PREFIX}users") {
        val args = call.request.queryParameters
        val id = args["id"]
        val name = args["user_name"]
        val email = args["email"]
        val password = args["password"]
        usersReceiver.update(id, name, email, password)
    }
    put("${API_PREFIX}users") {
        val args = call.request.queryParameters
        val id = args["user_id"]
        val name = args["user_name"]
        val email = args["email"]
        val password = args["password"]
        usersReceiver.register(id, name, email, password)
    }
    delete("${API_PREFIX}users") {
        val args = call.request.queryParameters
        val id = args["id"]
        usersReceiver.delete(id)
    }
    get("${API_PREFIX}users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        usersReceiver.getFavourites(userId)
    }
    put("${API_PREFIX}users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        val cityId = call.request.queryParameters["city_id"]
        usersReceiver.addToFavourites(userId, cityId)
    }

    delete("${API_PREFIX}users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        val cityId = call.request.queryParameters["city_id"]
        usersReceiver.removeFromFavourites(userId, cityId)
    }
}

fun Routing.weatherRooting() {
    get("${API_PREFIX}cities/{city_id}/hours_weather.json") {
        val userId = call.request.queryParameters["user_id"]
        val cityId = call.parameters["city_id"]
        weatherReceiver.getHourlyWeather(userId, cityId)
    }
    get("${API_PREFIX}cities/{city_id}/forecasts") {
        val cityId = call.parameters["city_id"]
        val args = call.request.queryParameters
        val userId = args["user_id"]
        val startEpoch = args["start"]
        val endEpoch = args["end"]
        weatherReceiver.getForecast(userId, cityId, startEpoch, endEpoch)
    }
    get("${API_PREFIX}conditions") {
        val args = call.request.queryParameters
        val id = args["user_id"]
        weatherReceiver.getConditions(id)
    }
}

fun Routing.citiesRouting() {
    get("${API_PREFIX}cities") {
        val args = call.request.queryParameters
        val id = args["user_id"]
        val query = args["query_line"]
        citiesReceiver.search(id, query)
    }
}