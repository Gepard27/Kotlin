package ru.campus.equipment

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import ru.campus.equipment.application.ApplicationException

class ApplicationExceptionTest {
    @Test
    fun `application exception keeps status and code`() {
        val exception =
            assertThrows(ApplicationException::class.java) { throw ApplicationException(409, "BOOKING_CONFLICT", "Equipment is reserved") }
        assertEquals(409, exception.status)
        assertEquals("BOOKING_CONFLICT", exception.code)
    }
}
