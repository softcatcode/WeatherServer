package com.softcat.di

import com.google.gson.Gson
import com.softcat.data.implementations.FavouritesRepositoryImpl
import com.softcat.data.implementations.ProvideWeatherRepositoryImpl
import com.softcat.data.implementations.SearchRepositoryImpl
import com.softcat.data.implementations.UserRepositoryImpl
import com.softcat.data.network.ApiUrlProvider
import com.softcat.domain.interfaces.FavouritesRepository
import com.softcat.domain.interfaces.ProvideWeatherRepository
import com.softcat.domain.interfaces.SearchRepository
import com.softcat.domain.interfaces.UserRepository
import com.softcat.domain.usecases.FavouriteUseCase
import com.softcat.domain.usecases.SearchUseCase
import com.softcat.domain.usecases.UserUseCase
import com.softcat.domain.usecases.WeatherUseCase
import com.softcat.domain.usecases.domain.usecases.SaveCityUseCase
import com.softcat.presentation.CitiesReceiver
import com.softcat.presentation.UsersReceiver
import com.softcat.presentation.WeatherReceiver
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val dataModule = module {
    single {
        HttpClient(CIO) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(
                    Json {
                        encodeDefaults = true
                        ignoreUnknownKeys = true
                    }
                )
            }
        }
    }
    single<ProvideWeatherRepository> { ProvideWeatherRepositoryImpl(get(), get()) }
    single<UserRepository> { UserRepositoryImpl() }
    single<FavouritesRepository> { FavouritesRepositoryImpl() }
    single<SearchRepository> { SearchRepositoryImpl(get(), get()) }
    single { ApiUrlProvider() }
}

val domainModule = module {
    single { WeatherUseCase(get()) }
    single { SearchUseCase(get()) }
    single { FavouriteUseCase(get(), get()) }
    single { UserUseCase(get()) }
    single { SaveCityUseCase(get()) }
}

val presentationModule = module {
    single { UsersReceiver(get(), get(), get()) }
    single { CitiesReceiver(get()) }
    single { WeatherReceiver(get(), get()) }
    single { Gson() }
}