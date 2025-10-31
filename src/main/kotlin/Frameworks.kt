package com.softcat

import com.softcat.di.dataModule
import com.softcat.di.domainModule
import com.softcat.di.presentationModule
import io.ktor.server.application.*
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureFrameworks() {
    install(Koin) {
        slf4jLogger()
        modules(presentationModule, dataModule, domainModule)
    }
}
