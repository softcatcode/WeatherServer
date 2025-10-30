package com.softcat

import com.softcat.presentation.CitiesReceiver
import com.softcat.presentation.UsersRequestReceiver
import com.softcat.presentation.WeatherReceiver
import io.ktor.server.application.*
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.routing.*
import com.vladsch.flexmark.html.HtmlRenderer
import com.vladsch.flexmark.parser.Parser
import com.vladsch.flexmark.util.ast.Node
import io.ktor.http.*
import io.ktor.server.http.content.staticResources
import io.ktor.server.response.*
import java.io.InputStream

private val usersReceiver = UsersRequestReceiver()
private val weatherReceiver = WeatherReceiver()
private val citiesReceiver = CitiesReceiver()

private const val API_PREFIX = "api/v1"

fun Application.configureRouting() {
    routing {
        swaggerUI(API_PREFIX, "weather_api.yaml")
        usersRouting()
        weatherRouting()
        citiesRouting()
        readmeRouting()
        helloRouting()
        managementRouting()
    }
}

fun Routing.managementRouting() {
    get("/management") {
        val readmeStream: InputStream = this::class.java.classLoader.getResourceAsStream("management.html")
            ?: throw RuntimeException("management.html not found")
        val html = readmeStream.reader().readText()
        call.respondText(html)
    }
}

fun Routing.helloRouting() {
    get("/") {
        val readmeStream: InputStream = this::class.java.classLoader.getResourceAsStream("index.html")
            ?: throw RuntimeException("index.html not found")
        val html = readmeStream.reader().readText()
        call.respondText(html)
    }
    get("/status") {
        val readmeStream: InputStream = this::class.java.classLoader.getResourceAsStream("status.html")
            ?: throw RuntimeException("status.html not found")
        val html = readmeStream.reader().readText()
        call.respondText(html)
    }
    get("/reserved/") {
        val readmeStream: InputStream = this::class.java.classLoader.getResourceAsStream("index.html")
            ?: throw RuntimeException("index.html not found")
        val html = readmeStream.reader().readText()
        call.respondText(html)
    }
}

fun Routing.readmeRouting() {
    staticResources("/images", "images")
    val parser = Parser.builder().build()
    val renderer = HtmlRenderer.builder().build()
    get("/documentation") {
        val readmeStream: InputStream = this::class.java.classLoader.getResourceAsStream("README.md")
            ?: throw RuntimeException("README.md not found")

        val markdownText = readmeStream.reader().readText()
        val document: Node = parser.parse(markdownText)
        val html = renderer.render(document)

        val fullHtml = """
                <!DOCTYPE html>
                <html>
                <head><meta charset="UTF-8"><title>README</title></head>
                <body>
                    $html
                </body>
                </html>
            """.trimIndent()

        call.respondText(fullHtml, ContentType.Text.Html)
    }
}

fun Routing.usersRouting() {
    get("$API_PREFIX/users") {
        val args = call.request.queryParameters
        val name = args["user_name"]
        val password = args["password"]
        usersReceiver.logIn(name, password)
    }
    post("$API_PREFIX/users") {
        val args = call.request.queryParameters
        val id = args["id"]
        val name = args["user_name"]
        val email = args["email"]
        val password = args["password"]
        usersReceiver.update(id, name, email, password)
    }
    put("$API_PREFIX/users/{user_id}") {
        val args = call.request.queryParameters
        val id = call.queryParameters["user_id"]
        val name = args["user_name"]
        val email = args["email"]
        val password = args["password"]
        usersReceiver.register(id, name, email, password)
    }
    delete("$API_PREFIX/users/{user_id}") {
        val args = call.request.queryParameters
        val id = call.queryParameters["user_id"]
        usersReceiver.delete(id)
    }
    get("$API_PREFIX/users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        usersReceiver.getFavourites(userId)
    }
    put("$API_PREFIX/users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        val cityId = call.request.queryParameters["city_id"]
        usersReceiver.addToFavourites(userId, cityId)
    }

    delete("$API_PREFIX/users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        val cityId = call.request.queryParameters["city_id"]
        usersReceiver.removeFromFavourites(userId, cityId)
    }
}

fun Routing.weatherRouting() {
    get("$API_PREFIX/cities/{city_id}/hours_weather.json") {
        val userId = call.request.queryParameters["user_id"]
        val cityId = call.parameters["city_id"]
        weatherReceiver.getHourlyWeather(userId, cityId)
    }
    get("$API_PREFIX/cities/{city_id}/forecasts") {
        val cityId = call.parameters["city_id"]
        val args = call.request.queryParameters
        val userId = args["user_id"]
        val startEpoch = args["start"]
        val endEpoch = args["end"]
        weatherReceiver.getForecast(userId, cityId, startEpoch, endEpoch)
    }
    get("$API_PREFIX/conditions") {
        val args = call.request.queryParameters
        val id = args["user_id"]
        weatherReceiver.getConditions(id)
    }
}

fun Routing.citiesRouting() {
    get("$API_PREFIX/cities") {
        val args = call.request.queryParameters
        val id = args["user_id"]
        val query = args["query_line"]
        citiesReceiver.search(id, query)
    }
}