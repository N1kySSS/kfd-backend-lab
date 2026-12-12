package io.github.nikysss.hospital.service

import io.github.nikysss.hospital.dto.AppointmentPageResponse
import io.github.nikysss.hospital.dto.AppointmentResponse
import io.github.nikysss.hospital.dto.CreateAppointmentRequest
import io.github.nikysss.hospital.entity.AppointmentStatus

interface AppointmentService {

    fun create(request: CreateAppointmentRequest): AppointmentResponse

    fun get(id: Long): AppointmentResponse

    fun list(status: AppointmentStatus?, limit: Int, cursor: String?): AppointmentPageResponse

    fun cancel(id: Long): AppointmentResponse
}
