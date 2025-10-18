package com.softcat

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello World!")
        }
    }
}

fun Routing.usersRooting() {
    get("/users.json") {

    }
    post("/users.json") {

    }
    put("/users.json") {

    }
    delete("/users.json") {
        
    }
}

fun Routing.weatherRooting() {
    get("/current.json") {

    }
    get("/forecast.json") {

    }
    get("/history.json") {

    }
    get("/conditions.json") {

    }
}

fun Routing.citiesRouting() {
    get("/search.json") {

    }
}