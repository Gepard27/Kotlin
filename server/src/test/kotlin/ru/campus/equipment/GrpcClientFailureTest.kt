package ru.campus.equipment

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import ru.campus.equipment.infrastructure.EquipmentGrpcClient

class GrpcClientFailureTest {
    @Test
    fun `unavailable equipment service fails the call`() {
        val client = EquipmentGrpcClient("127.0.0.1", 1)
        try {
            assertThrows(Exception::class.java) { client.check(java.util.UUID.randomUUID()) }
        } finally {
            client.close()
        }
    }
}
