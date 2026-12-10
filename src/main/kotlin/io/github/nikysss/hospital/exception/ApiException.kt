package io.github.nikysss.hospital.exception

import org.springframework.http.HttpStatus

class ApiException(
    val status: HttpStatus,
    val problemType: String,
    val title: String,
    message: String
) : RuntimeException(message)
