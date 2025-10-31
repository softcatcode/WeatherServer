package com.softcat.data.exceptions

class InvalidUserIdException(id: String): Exception("User id \'$id\' is invalid.")