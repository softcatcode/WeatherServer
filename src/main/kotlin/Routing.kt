package com.softcat

import com.softcat.presentation.CitiesReceiver
import com.softcat.presentation.UsersRequestReceiver
import com.softcat.presentation.WeatherReceiver
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

private val usersReceiver = UsersRequestReceiver()
private val weatherReceiver = WeatherReceiver()
private val citiesReceiver = CitiesReceiver()

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        usersRooting()
        weatherRooting()
        citiesRouting()
    }
}

fun Routing.usersRooting() {
    get("/users.json") {
        val args = call.request.queryParameters
        val name = args["username"]
        val password = args["password"]
        usersReceiver.logIn(name, password)
    }
    post("/users.json") {
        val args = call.request.queryParameters
        val id = args["id"]
        val name = args["username"]
        val email = args["email"]
        val password = args["password"]
        usersReceiver.update(id, name, email, password)
    }
    put("/users.json") {
        val args = call.request.queryParameters
        val name = args["username"]
        val email = args["email"]
        val password = args["password"]
        usersReceiver.register(name, email, password)
    }
    delete("/users.json") {
        val args = call.request.queryParameters
        val id = args["id"]
        usersReceiver.delete(id)
    }
}

fun Routing.weatherRooting() {
    get("/current.json") {
        val args = call.request.queryParameters
        val id = args["userid"]
        val query = args["q"]
        weatherReceiver.getHourlyWeather(id, query)
    }
    get("/forecast.json") {
        val args = call.request.queryParameters
        val id = args["userid"]
        val query = args["q"]
        val days = args["days"]
        weatherReceiver.getForecast(id, query, days)
    }
    get("/history.json") {
        val args = call.request.queryParameters
        val id = args["userid"]
        val query = args["q"]
        val startDate = args["dt"]
        val endDate = args["end_dt"]
        weatherReceiver.getHistory(id, query, startDate, endDate)
    }
    get("/conditions.json") {
        val args = call.request.queryParameters
        val id = args["userid"]
        weatherReceiver.getConditions(id)
    }
}

fun Routing.citiesRouting() {
    get("/search.json") {
        val args = call.request.queryParameters
        val id = args["userid"]
        val query = args["q"]
        citiesReceiver.search(id, query)
    }
}