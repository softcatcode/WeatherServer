package com.softcat

import com.softcat.ConstantProvider.API_PREFIX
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
import org.koin.ktor.ext.inject
import java.io.InputStream

fun Application.configureRouting() {
    routing {
        swaggerUI(API_PREFIX, "weather_api.yaml")
        weatherRouting()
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
    get("/role") {
        val readmeStream: InputStream = this::class.java.classLoader.getResourceAsStream("status.html")
            ?: throw RuntimeException("role.html not found")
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

fun Routing.weatherRouting() {
    val weatherReceiver: WeatherReceiver by inject()

    get("$API_PREFIX/cities/{city_id}/hours_weather") {
        val userId = call.request.queryParameters["user_id"]
        val cityId = call.parameters["city_id"]
        val (code, response) = weatherReceiver.getHourlyWeather(userId, cityId)
        call.respond(code, response)
    }
    get("$API_PREFIX/cities/{city_id}/forecasts") {
        val cityId = call.parameters["city_id"]
        val args = call.request.queryParameters
        val userId = args["user_id"]
        val startEpoch = args["start"]
        val endEpoch = args["end"]
        val (code, response) = weatherReceiver.getForecast(userId, cityId, startEpoch, endEpoch)
        call.respond(code, response)
    }
    get("$API_PREFIX/conditions") {
        val args = call.request.queryParameters
        val id = args["user_id"]
        val (code, response) = weatherReceiver.getConditions(id)
        call.respond(code, response)
    }
}