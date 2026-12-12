package io.github.nikysss.hospital

import io.github.nikysss.hospital.entity.Appointment
import io.github.nikysss.hospital.entity.AppointmentStatus
import io.github.nikysss.hospital.exception.ApiException
import io.github.nikysss.hospital.utils.buildPage
import io.github.nikysss.hospital.utils.checkLimit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import java.time.LocalDate
import java.time.LocalTime
import kotlin.jvm.java

class PagingTest {
    private fun appointment(id: Long): Appointment {
        return Appointment(
            id = id,
            doctorId = 1,
            date = LocalDate.of(2027, 1, 15),
            time = LocalTime.of(10, 0),
            patientEmail = "a@example.com",
            status = AppointmentStatus.ACTIVE
        )
    }

    @Test
    fun nextPage() {
        val rows = listOf(appointment(1), appointment(2), appointment(3))
        val page = buildPage(rows, 2)

        assertEquals(2, page.items.size)
        assertEquals("2", page.nextCursor)
    }

    @Test
    fun lastPage() {
        val rows = listOf(appointment(1), appointment(2))
        val page = buildPage(rows, 2)

        assertEquals(2, page.items.size)
        assertNull(page.nextCursor)
    }

    @Test
    fun badLimit() {
        val tooSmall = assertThrows(ApiException::class.java) { checkLimit(0) }
        val tooBig = assertThrows(ApiException::class.java) { checkLimit(101) }

        assertEquals(HttpStatus.BAD_REQUEST, tooSmall.status)
        assertEquals(HttpStatus.BAD_REQUEST, tooBig.status)
    }
}
