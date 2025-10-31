package com.softcat.data.exceptions

class LogInFailedException(name: String, password: String): Exception(
    "Log in failed. User \'$name\' does not exist or incorrect password (\'$password\')."
)