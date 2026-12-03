package ru.campus.equipment.application

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.campus.equipment.domain.Booking
import ru.campus.equipment.domain.BookingStatus
import ru.campus.equipment.domain.Role
import ru.campus.equipment.infrastructure.BookingEventPublisher
import ru.campus.equipment.infrastructure.BookingStore
import ru.campus.equipment.infrastructure.EquipmentGrpcClient
import ru.campus.equipment.infrastructure.EquipmentStore
import ru.campus.equipment.infrastructure.UserStore
import java.time.Instant
import java.util.UUID

@Service
class BookingService(
    private val bookings: BookingStore,
    private val equipment: EquipmentStore,
    private val users: UserStore,
    private val equipmentClient: EquipmentGrpcClient,
    private val events: BookingEventPublisher,
) {
    @Transactional
    fun create(
        apiKey: String,
        equipmentId: UUID,
        startsAt: Instant,
        endsAt: Instant,
        purpose: String,
    ): Booking {
        val checks =
            runBlocking {
                coroutineScope {
                    listOf(
                        async(Dispatchers.IO) { users.findByApiKey(apiKey) },
                        async(Dispatchers.IO) { equipmentClient.check(equipmentId) },
                    ).awaitAll()
                }
            }
        val user = checks[0] as ru.campus.equipment.domain.User? ?: throw ApplicationException(401, "UNAUTHORIZED", "Invalid API key")
        if (!startsAt.isBefore(endsAt) ||
            !startsAt.isAfter(Instant.now())
        ) {
            throw ApplicationException(400, "INVALID_PERIOD", "Invalid booking period")
        }
        if (!(checks[1] as Boolean) ||
            equipment.findById(equipmentId)?.status != ru.campus.equipment.domain.EquipmentStatus.ACTIVE
        ) {
            throw ApplicationException(409, "EQUIPMENT_UNAVAILABLE", "Equipment is unavailable")
        }
        val booking = Booking(UUID.randomUUID(), user.id, equipmentId, startsAt, endsAt, purpose, BookingStatus.PENDING, Instant.now())
        bookings.insert(booking)
        return booking
    }

    @Transactional
    fun approve(
        apiKey: String,
        id: UUID,
    ): Booking {
        val user = users.findByApiKey(apiKey) ?: throw ApplicationException(401, "UNAUTHORIZED", "Invalid API key")
        if (user.role == Role.USER) throw ApplicationException(403, "FORBIDDEN", "Staff role is required")
        val booking = bookings.findByIdForUpdate(id) ?: throw ApplicationException(404, "NOT_FOUND", "Booking not found")
        if (booking.status != BookingStatus.PENDING) throw ApplicationException(409, "INVALID_STATUS", "Booking is not pending")
        if (bookings.hasApprovedOverlap(booking)) throw ApplicationException(409, "BOOKING_CONFLICT", "Equipment is already reserved")
        val approved = booking.copy(status = BookingStatus.APPROVED)
        bookings.updateStatus(approved.id, approved.status)
        events.approved(approved)
        return approved
    }

    @Transactional(readOnly = true)
    fun list(apiKey: String): List<Booking> {
        val user = users.findByApiKey(apiKey) ?: throw ApplicationException(401, "UNAUTHORIZED", "Invalid API key")
        return if (user.role == Role.USER) bookings.findByUser(user.id) else bookings.findAll()
    }
}
