package io.github.nikysss.hospital.utils

import io.github.nikysss.hospital.dto.AppointmentPageResponse
import io.github.nikysss.hospital.dto.toResponse
import io.github.nikysss.hospital.entity.Appointment
import io.github.nikysss.hospital.exception.ApiException
import org.springframework.http.HttpStatus

const val MAX_LIMIT = 100

fun checkLimit(limit: Int) {
    if (limit !in 1..MAX_LIMIT) {
        throw ApiException(
            HttpStatus.BAD_REQUEST,
            "validation-error",
            "Validation error",
            "limit должен быть от 1 до $MAX_LIMIT"
        )
    }
}

fun parseCursor(cursor: String?): Long {
    if (cursor == null) {
        return 0L
    }

    val id = cursor.toLongOrNull()

    if (id == null || id < 0) {
        throw ApiException(
            HttpStatus.BAD_REQUEST,
            "validation-error",
            "Validation error",
            "cursor задан неверно"
        )
    }

    return id
}

fun buildPage(rows: List<Appointment>, limit: Int): AppointmentPageResponse {
    if (rows.size > limit) {
        val items = rows.take(limit)
        return AppointmentPageResponse(items.map { toResponse(it) }, items.last().id.toString())
    }

    return AppointmentPageResponse(rows.map { toResponse(it) }, null)
}
