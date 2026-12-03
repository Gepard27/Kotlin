package ru.campus.equipment.domain

import java.time.Instant
import java.util.UUID

data class Booking(
    val id: UUID,
    val userId: UUID,
    val equipmentId: UUID,
    val startsAt: Instant,
    val endsAt: Instant,
    val purpose: String,
    val status: BookingStatus,
    val createdAt: Instant
)

