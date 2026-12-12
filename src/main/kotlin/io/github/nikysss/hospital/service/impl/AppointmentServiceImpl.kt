package io.github.nikysss.hospital.service.impl

import io.github.nikysss.hospital.dto.AppointmentPageResponse
import io.github.nikysss.hospital.dto.AppointmentResponse
import io.github.nikysss.hospital.dto.CreateAppointmentRequest
import io.github.nikysss.hospital.dto.toResponse
import io.github.nikysss.hospital.entity.AppointmentStatus
import io.github.nikysss.hospital.exception.ApiException
import io.github.nikysss.hospital.repository.AppointmentRepository
import io.github.nikysss.hospital.service.AppointmentService
import io.github.nikysss.hospital.utils.buildPage
import io.github.nikysss.hospital.utils.checkLimit
import io.github.nikysss.hospital.utils.parseCursor
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.LocalTime

@Service
class AppointmentServiceImpl(private val repository: AppointmentRepository) : AppointmentService {
    override fun create(request: CreateAppointmentRequest): AppointmentResponse {
        val time = LocalTime.parse(request.time)

        if (LocalDateTime.of(request.date, time).isBefore(LocalDateTime.now())) {
            throw ApiException(
                HttpStatus.BAD_REQUEST,
                "slot-in-past",
                "Time has already passed",
                "Нельзя записаться на время, которое уже прошло"
            )
        }

        try {
            val appointment = repository.insert(request.doctorId, request.date, time, request.patientEmail)

            return toResponse(appointment)
        } catch (e: DataIntegrityViolationException) {
            val text = e.mostSpecificCause.message ?: ""

            if (text.contains("uq_active_appointment")) {
                throw ApiException(
                    HttpStatus.CONFLICT,
                    "slot-already-taken",
                    "Slot is already taken",
                    "Врач уже занят в это время"
                )
            }

            if (text.contains("appointments_doctor_fk")) {
                throw ApiException(
                    HttpStatus.NOT_FOUND,
                    "doctor-not-found",
                    "Doctor not found",
                    "Врач с номером ${request.doctorId} не найден"
                )
            }

            throw e
        }
    }

    override fun get(id: Long): AppointmentResponse {
        val appointment = repository.findById(id) ?: throw appointmentNotFound(id)

        return toResponse(appointment)
    }

    override fun list(status: AppointmentStatus?, limit: Int, cursor: String?): AppointmentPageResponse {
        checkLimit(limit)

        val afterId = parseCursor(cursor)
        val rows = repository.findPage(status, afterId, limit + 1)

        return buildPage(rows, limit)
    }

    override fun cancel(id: Long): AppointmentResponse {
        val changed = repository.cancelIfActive(id)
        val appointment = repository.findById(id) ?: throw appointmentNotFound(id)

        if (changed == 0) {
            throw ApiException(
                HttpStatus.CONFLICT,
                "appointment-already-cancelled",
                "Appointment is already cancelled",
                "Заявка $id уже отменена"
            )
        }

        return toResponse(appointment)
    }

    private fun appointmentNotFound(id: Long): ApiException {
        return ApiException(
            HttpStatus.NOT_FOUND,
            "appointment-not-found",
            "Appointment not found",
            "Заявка с номером $id не найдена"
        )
    }
}
