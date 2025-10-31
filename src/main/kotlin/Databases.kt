package com.softcat

import com.softcat.ConstantProvider.API_PREFIX
import com.softcat.data.database.CityService
import com.softcat.data.database.UserService
import com.softcat.presentation.CitiesReceiver
import com.softcat.presentation.UsersReceiver
import io.ktor.server.application.*
import io.ktor.server.response.respond
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject
import java.sql.Connection
import java.sql.DriverManager

fun Application.configureDatabases() {
    val dbConnection: Connection = connectToPostgres(embedded = true)
    val userService = UserService(dbConnection)
    val cityService = CityService(dbConnection)
    routing {
        usersRouting(userService, cityService)
        citiesRouting(cityService)
    }
}
/**
 * Makes a connection to a Postgres database.
 *
 * In order to connect to your running Postgres process,
 * please specify the following parameters in your configuration file:
 * - postgres.url -- Url of your running database process.
 * - postgres.user -- Username for database connection
 * - postgres.password -- Password for database connection
 *
 * If you don't have a database process running yet, you may need to [download]((https://www.postgresql.org/download/))
 * and install Postgres and follow the instructions [here](https://postgresapp.com/).
 * Then, you would be able to edit your url,  which is usually "jdbc:postgresql://host:port/database", as well as
 * user and password values.
 *
 *
 * @param embedded -- if [true] defaults to an embedded database for tests that runs locally in the same process.
 * In this case you don't have to provide any parameters in configuration file, and you don't have to run a process.
 *
 * @return [Connection] that represent connection to the database. Please, don't forget to close this connection when
 * your application shuts down by calling [Connection.close]
 * */
fun Application.connectToPostgres(embedded: Boolean): Connection {
    Class.forName("org.postgresql.Driver")
    if (embedded) {
        return DriverManager.getConnection("jdbc:postgresql://localhost:5432/weather_server", "danmac", "IQ38k56NT")
    } else {
        val url = environment.config.property("postgres.url").getString()
        log.info("Connecting to postgres database at $url")
        val user = environment.config.property("postgres.user").getString()
        val password = environment.config.property("postgres.password").getString()

        return DriverManager.getConnection(url, user, password)
    }
}

fun Routing.usersRouting(userService: UserService, cityService: CityService) {
    val usersReceiver: UsersReceiver by inject()

    get("$API_PREFIX/users") {
        val args = call.request.queryParameters
        val name = args["user_name"]
        val password = args["password"]
        val (code, response) = usersReceiver.logIn(userService, name, password)
        call.respond(code, response)
    }
    post("$API_PREFIX/users") {
        val args = call.request.queryParameters
        val name = args["user_name"]
        val email = args["email"]
        val password = args["password"]
        val (code, response) = usersReceiver.register(userService, name, email, password)
        call.respond(code, response)
    }
    put("$API_PREFIX/users/{user_id}") {
        val args = call.request.queryParameters
        val id = call.parameters["user_id"]
        val name = args["user_name"]
        val email = args["email"]
        val password = args["password"]
        val (code, response) = usersReceiver.update(userService, id, name, email, password)
        call.respond(code, response)
    }
    delete("$API_PREFIX/users/{user_id}") {
        val id = call.parameters["user_id"]
        val (code, response) = usersReceiver.delete(userService, id)
        call.respond(code, response)
    }
    get("$API_PREFIX/users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        val (code, response) = usersReceiver.getFavourites(cityService, userId)
        call.respond(code, response)
    }
    put("$API_PREFIX/users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        val cityId = call.request.queryParameters["city_id"]
        val (code, response) = usersReceiver.addToFavourites(cityService, userId,cityId)
        call.respond(code, response)
    }

    delete("$API_PREFIX/users/{user_id}/favourites") {
        val userId = call.parameters["user_id"]
        val cityId = call.request.queryParameters["city_id"]
        val (code, response) = usersReceiver.removeFromFavourites(cityService, userId, cityId)
        call.respond(code, response)
    }
}

fun Routing.citiesRouting(service: CityService) {
    val citiesReceiver: CitiesReceiver by inject()

    get("$API_PREFIX/cities") {
        val args = call.request.queryParameters
        val id = args["user_id"]
        val query = args["query_line"]
        val (code, result) = citiesReceiver.search(service, id, query)
        call.respond(code, result)
    }
}