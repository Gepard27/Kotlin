package ru.campus.equipment.api

import ru.campus.equipment.domain.Booking
import ru.campus.equipment.domain.Equipment
import java.time.Instant
import java.util.UUID

data class EquipmentRequest(
    val inventoryNumber: String,
    val name: String,
    val category: String,
    val location: String,
)

data class BookingRequest(
    val equipmentId: UUID,
    val startsAt: Instant,
    val endsAt: Instant,
    val purpose: String,
)

data class EquipmentResponse(
    val id: UUID,
    val inventoryNumber: String,
    val name: String,
    val category: String,
    val location: String,
    val status: String,
)

data class BookingResponse(
    val id: UUID,
    val equipmentId: UUID,
    val startsAt: Instant,
    val endsAt: Instant,
    val purpose: String,
    val status: String,
)

fun equipmentResponse(equipment: Equipment) =
    EquipmentResponse(
        equipment.id,
        equipment.inventoryNumber,
        equipment.name,
        equipment.category,
        equipment.location,
        equipment.status.name,
    )

fun bookingResponse(booking: Booking) =
    BookingResponse(booking.id, booking.equipmentId, booking.startsAt, booking.endsAt, booking.purpose, booking.status.name)
