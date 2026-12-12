package io.github.nikysss.hospital.entity

import java.time.LocalDate
import java.time.LocalTime

enum class AppointmentStatus {
    ACTIVE,
    CANCELLED
}

data class Appointment(
    val id: Long,
    val doctorId: Long,
    val date: LocalDate,
    val time: LocalTime,
    val patientEmail: String,
    val status: AppointmentStatus
)
