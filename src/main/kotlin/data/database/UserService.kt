package com.softcat.data.database

import com.softcat.data.exceptions.LogInFailedException
import com.softcat.domain.entities.User
import java.sql.Connection
import java.sql.Statement

class UserService(private val connection: Connection) {

    companion object {
        private val CREATE_TABLE_USERS = """
            create table if not exists users(
                id char(100) not null primary key,
                name char(100) not null unique,
                role char(10) not null,
                email char(100) not null,
                password char(100) not null,
                register_epoch int not null
            );
        """.trimIndent()

        private const val SELECT_USER_BY_NAME_AND_PASSWORD = "select * from users where name = ? and password = ?;"
        private val INSERT_USER = """
            insert into users(id, name, role, email, password, register_epoch)
            values(?, ?, ?, ?, ?, ?)
            on conflict (id) do nothing;
        """.trimIndent()
        private const val GET_USER = "select * from users where id = ?;"
        private const val UPDATE_USER = "update users set name = ?, email = ?, password = ? where id = ?;"
        private const val CLEAR_FAVOURITES = "delete from favourites where uid = ?;"
        private const val DELETE_USER = "delete from users where id = ?;"
    }

    init {
        val statement = connection.createStatement()
        statement.executeUpdate(CREATE_TABLE_USERS)
    }

    fun create(user: User) {
        val statement = connection.prepareStatement(INSERT_USER, Statement.RETURN_GENERATED_KEYS)
        statement.setString(1, user.id)
        statement.setString(2, user.name)
        statement.setString(3, user.role.name)
        statement.setString(4, user.email)
        statement.setString(5, user.password)
        statement.setLong(6, user.registerEpoch)
        statement.executeUpdate()
    }

    fun logIn(name: String, password: String): User {
        val statement = connection.prepareStatement(SELECT_USER_BY_NAME_AND_PASSWORD)
        statement.setString(1, name)
        statement.setString(2, password)
        val resultSet = statement.executeQuery()

        if (resultSet.next()) {
            val id = resultSet.getString("id").trim()
            val email = resultSet.getString("email").trim()
            val role = User.Role.valueOf(resultSet.getString("role").trim())
            val registerEpoch = resultSet.getLong("register_epoch")
            return User(id, name, role, email, password, registerEpoch)
        } else {
            throw LogInFailedException(name, password)
        }
    }

    fun update(id: String, name: String?, email: String?, password: String?): User {
        val user = getUser(id)
        val name = name ?: user.name
        val email = email ?: user.email
        val password = password ?: user.password
        val statement = connection.prepareStatement(UPDATE_USER)
        statement.setString(1, name)
        statement.setString(2, email)
        statement.setString(3, password)
        statement.setString(4, id)
        statement.executeUpdate()
        return getUser(id)
    }

    fun delete(id: String): User {
        clearFavourites(id)
        val statement = connection.prepareStatement(DELETE_USER)
        statement.setString(1, id)
        val user = getUser(id)
        statement.executeUpdate()
        return user
    }

    private fun clearFavourites(id: String) {
        val statement = connection.prepareStatement(CLEAR_FAVOURITES)
        statement.setString(1, id)
        statement.executeUpdate()
    }

    fun getUser(id: String): User {
        val statement = connection.prepareStatement(GET_USER)
        statement.setString(1, id)
        val resultSet = statement.executeQuery()

        if (resultSet.next()) {
            val id = resultSet.getString("id").trim()
            val email = resultSet.getString("email").trim()
            val name = resultSet.getString("name").trim()
            val password = resultSet.getString("password").trim()
            val role = User.Role.valueOf(resultSet.getString("role").trim())
            val registerEpoch = resultSet.getLong("register_epoch")
            return User(id, name, role, email, password, registerEpoch)
        } else {
            throw Exception("User with id $id does not exist.")
        }
    }
}