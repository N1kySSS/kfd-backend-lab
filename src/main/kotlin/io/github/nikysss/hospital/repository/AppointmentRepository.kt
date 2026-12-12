package io.github.nikysss.hospital.repository

import io.github.nikysss.hospital.entity.Appointment
import io.github.nikysss.hospital.entity.AppointmentStatus
import org.springframework.jdbc.core.RowMapper
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalTime

@Repository
class AppointmentRepository(private val jdbc: JdbcClient) {

    private val columns = "id, doctor_id, appointment_date, appointment_time, patient_email, status"

    private val rowMapper = RowMapper<Appointment> { rs, _ ->
        Appointment(
            id = rs.getLong("id"),
            doctorId = rs.getLong("doctor_id"),
            date = rs.getObject("appointment_date", LocalDate::class.java),
            time = rs.getObject("appointment_time", LocalTime::class.java),
            patientEmail = rs.getString("patient_email"),
            status = AppointmentStatus.valueOf(rs.getString("status"))
        )
    }

    fun insert(doctorId: Long, date: LocalDate, time: LocalTime, email: String): Appointment {
        return jdbc.sql(
            """
            INSERT INTO appointments (doctor_id, appointment_date, appointment_time, patient_email, status)
            VALUES (:doctorId, :date, :time, :email, 'ACTIVE')
            RETURNING $columns
            """.trimIndent()
        )
            .param("doctorId", doctorId)
            .param("date", date)
            .param("time", time)
            .param("email", email)
            .query(rowMapper)
            .single()
    }

    fun findById(id: Long): Appointment? {
        return jdbc.sql("SELECT $columns FROM appointments WHERE id = :id".trimIndent())
            .param("id", id)
            .query(rowMapper)
            .optional()
            .orElse(null)
    }

    fun findPage(status: AppointmentStatus?, afterId: Long, limit: Int): List<Appointment> {
        var sql = "SELECT $columns FROM appointments WHERE id > :afterId"

        if (status != null) {
            sql += " AND status = :status"
        }

        sql += " ORDER BY id limit :limit"

        var query = jdbc.sql(sql.trimIndent())
            .param("afterId", afterId)
            .param("limit", limit)

        if (status != null) {
            query = query.param("status", status.name)
        }

        return query.query(rowMapper).list()
    }

    fun cancelIfActive(id: Long): Int {
        return jdbc.sql("UPDATE appointments SET status = 'CANCELLED' WHERE id = :id AND status = 'ACTIVE'".trimIndent())
            .param("id", id)
            .update()
    }
}
