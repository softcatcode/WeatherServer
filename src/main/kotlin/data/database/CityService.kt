package com.softcat.data.database

import com.softcat.data.exceptions.data.exceptions.CityNotFoundException
import com.softcat.domain.entities.City
import java.sql.Connection
import java.sql.Statement

class CityService(private val connection: Connection) {

    companion object {
        private const val CREATE_TABLE_CITIES = """
            create table if not exists cities(
                id int primary key,
                name char(50),
                country char(50),
                region char(50),
                latitude float,
                longitude float
            );
        """
        private val CREATE_TABLE_FAVOURITES = """
            create table if not exists favourites(
            	uid Char(100),
            	cid Int,
            	
            	foreign key (uid) references users(id),
            	foreign key (cid) references cities(id),
                unique(uid, cid)
            );
        """.trimIndent()
        private const val SELECT_CITY_BY_ID = "select * from cities where id = ?;"
        private val INSERT_CITY = """
            insert into
            cities(id, name, country, region, latitude, longitude)
            values (?, ?, ?, ?, ?, ?)
            on conflict (id) do update
            set name=excluded.name, country = excluded.country, region = excluded.region;
        """.trimIndent()
        private const val ADD_TO_FAVOURITES = """
            insert into favourites values (?, ?)
            on conflict (uid, cid) do nothing;
        """
        private const val REMOVE_FROM_FAVOURITES = "delete from favourites where uid = ? and cid = ?;"
        private const val GET_FAVOURITES = """
            select id, name, country, region, latitude, longitude
            from favourites
            inner join cities on cities.id = favourites.cid
            where uid = ?;
        """
        private const val CITY_EXISTS = """
            select exists(select 1 from cities where id = ?);
        """
    }

    init {
        val statement = connection.createStatement()
        statement.executeUpdate(CREATE_TABLE_CITIES)
        statement.executeUpdate(CREATE_TABLE_FAVOURITES)
    }

    fun create(city: City) {
        val statement = connection.prepareStatement(INSERT_CITY, Statement.RETURN_GENERATED_KEYS)
        statement.setInt(1, city.id)
        statement.setString(2, city.name)
        statement.setString(3, city.country)
        statement.setString(4, city.region)
        statement.setFloat(5, city.latitude)
        statement.setFloat(6, city.longitude)
        statement.executeUpdate()
    }

    fun read(id: Int): City {
        val statement = connection.prepareStatement(SELECT_CITY_BY_ID)
        statement.setInt(1, id)
        val resultSet = statement.executeQuery()

        if (resultSet.next()) {
            val name = resultSet.getString("name").trim()
            val country = resultSet.getString("country").trim()
            val region = resultSet.getString("region").trim()
            val latitude = resultSet.getFloat("latitude")
            val longitude = resultSet.getFloat("longitude")
            return City(id, name, country, region, latitude, longitude)
        } else {
            throw CityNotFoundException(id)
        }
    }

    fun addToFavourites(userId: String, cityId: Int) {
        val statement = connection.prepareStatement(ADD_TO_FAVOURITES)
        statement.setString(1, userId)
        statement.setInt(2, cityId)
        statement.executeUpdate()
    }

    fun removeFromFavourites(userId: String, cityId: Int) {
        val statement = connection.prepareStatement(REMOVE_FROM_FAVOURITES)
        statement.setString(1, userId)
        statement.setInt(2, cityId)
        statement.executeUpdate()
    }

    fun getFavourites(userId: String): List<City> {
        val statement = connection.prepareStatement(GET_FAVOURITES)
        statement.setString(1, userId)
        val result = statement.executeQuery()
        val cityList = mutableListOf<City>()
        while (result.next()) {
            val id = result.getInt(1)
            val name = result.getString(2).trim()
            val country = result.getString(3).trim()
            val region = result.getString(4).trim()
            val lat = result.getFloat(5)
            val lon = result.getFloat(6)
            val city = City(id, name, country, region, lat, lon)
            cityList.add(city)
        }
        return cityList
    }

    fun saved(cityId: Int): Boolean {
        val statement = connection.prepareStatement(CITY_EXISTS)
        statement.setInt(1, cityId)
        val result = statement.executeQuery()
        result.next()
        return result.getBoolean(1)
    }
}