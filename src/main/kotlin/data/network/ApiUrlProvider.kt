package com.softcat.data.network

import java.net.URLEncoder
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

class ApiUrlProvider {

    companion object {
        private val API_KEY = System.getProperty("weatherApiKey")
        private const val BASE_URL = "http://api.weatherapi.com/v1/"
    }

    fun getForecastUrl(
        cityId: Int,
        startEpoch: Long,
        endEpoch: Long
    ): String {
        val days = if (endEpoch < 0) 2 else
            (endEpoch - startEpoch + 1) / (3600 * 24)
        return BASE_URL + "forecast.json?key=$API_KEY&q=id:$cityId&days=$days&aqi=no&alerts=no"
    }

    fun getWeatherTypesUrl(): String {
        return "https://www.weatherapi.com/docs/conditions.json"
    }

    fun getHourlyWeather(cityId: Int): String {
        return BASE_URL + "current.json?key=$API_KEY&q=id:$cityId&aqi=no"
    }

    fun getSearchCityUrl(query: String): String {
        val encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString())
        return BASE_URL + "search.json?key=$API_KEY&q=${encodedQuery}"
    }
}