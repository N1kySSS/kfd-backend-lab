package io.github.nikysss.hospital.controller

import io.github.nikysss.hospital.dto.AppointmentPageResponse
import io.github.nikysss.hospital.dto.AppointmentResponse
import io.github.nikysss.hospital.dto.CreateAppointmentRequest
import io.github.nikysss.hospital.entity.AppointmentStatus
import io.github.nikysss.hospital.service.AppointmentService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/appointments")
class AppointmentController(private val service: AppointmentService) {

    @PostMapping
    fun create(@Valid @RequestBody request: CreateAppointmentRequest): ResponseEntity<AppointmentResponse> {
        val appointment = service.create(request)

        return ResponseEntity
            .created(URI.create("/appointments/${appointment.id}"))
            .body(appointment)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): AppointmentResponse {
        return service.get(id)
    }

    @GetMapping
    fun list(
        @RequestParam(required = false) status: AppointmentStatus?,
        @RequestParam(defaultValue = "10") limit: Int,
        @RequestParam(required = false) cursor: String?
    ): AppointmentPageResponse {
        return service.list(status, limit, cursor)
    }

    @PostMapping("/{id}/cancellations")
    fun cancel(@PathVariable id: Long): AppointmentResponse {
        return service.cancel(id)
    }
}
