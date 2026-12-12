package io.github.nikysss.hospital.dto

import io.github.nikysss.hospital.entity.Appointment
import io.github.nikysss.hospital.entity.AppointmentStatus
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class CreateAppointmentRequest(
    @field:NotNull
    val doctorId: Long,

    @field:NotNull
    val date: LocalDate,

    @field:NotNull
    @field:Pattern(regexp = "^([01][0-9]|2[0-3]):(00|15|30|45)$")
    val time: String,

    @field:NotBlank
    @field:Email
    val patientEmail: String
)

data class AppointmentResponse(
    val id: Long,
    val doctorId: Long,
    val date: String,
    val time: String,
    val patientEmail: String,
    val status: AppointmentStatus
)

data class AppointmentPageResponse(
    val items: List<AppointmentResponse>,
    val nextCursor: String?
)

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

fun toResponse(appointment: Appointment): AppointmentResponse {
    return AppointmentResponse(
        id = appointment.id,
        doctorId = appointment.doctorId,
        date = appointment.date.toString(),
        time = appointment.time.format(timeFormat),
        patientEmail = appointment.patientEmail,
        status = appointment.status
    )
}
