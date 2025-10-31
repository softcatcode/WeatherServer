package com.softcat.data.network

import com.softcat.data.network.dto.CityDto
import com.softcat.data.network.dto.UserDto
import com.softcat.domain.entities.City
import com.softcat.domain.entities.User


fun User.toDto() = UserDto(
    id = id,
    name = name,
    role = role.name,
    email = email,
    password = password,
    registerEpoch = registerEpoch
)

fun City.toDto() = CityDto(
    id = id,
    name = name,
    lat = latitude,
    lon = longitude,
    region = region,
    country = country
)

fun CityDto.toEntity() = City(
    id = id,
    name = name,
    latitude = lat,
    longitude = lon,
    region = region,
    country = country
)

fun List<CityDto>.toListEntity() = map { it.toEntity() }