package ru.campus.equipment.infrastructure

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import ru.campus.equipment.domain.Booking
import ru.campus.equipment.domain.BookingStatus
import java.sql.Timestamp
import java.util.UUID

@Repository
class BookingStore(
    private val jdbc: JdbcTemplate,
) {
    fun insert(b: Booking) {
        jdbc.update(
            "INSERT INTO booking(id,user_id,equipment_id,starts_at,ends_at,purpose,status,created_at) VALUES (?,?,?,?,?,?,?,?)",
            b.id,
            b.userId,
            b.equipmentId,
            Timestamp.from(b.startsAt),
            Timestamp.from(b.endsAt),
            b.purpose,
            b.status.name,
            Timestamp.from(b.createdAt),
        )
    }

    fun findAll(): List<Booking> = jdbc.query("SELECT * FROM booking ORDER BY created_at DESC", mapper)

    fun findByUser(userId: UUID): List<Booking> =
        jdbc.query("SELECT * FROM booking WHERE user_id = ? ORDER BY created_at DESC", mapper, userId)

    fun findByIdForUpdate(id: UUID): Booking? = jdbc.query("SELECT * FROM booking WHERE id = ? FOR UPDATE", mapper, id).firstOrNull()

    fun updateStatus(
        id: UUID,
        status: BookingStatus,
    ) {
        jdbc.update("UPDATE booking SET status = ? WHERE id = ?", status.name, id)
    }

    fun hasApprovedOverlap(b: Booking): Boolean =
        jdbc.queryForObject(
            "SELECT COUNT(*) > 0 FROM booking WHERE equipment_id=? AND status='APPROVED' AND starts_at < ? AND ends_at > ?",
            Boolean::class.java,
            b.equipmentId,
            Timestamp.from(b.endsAt),
            Timestamp.from(b.startsAt),
        ) ==
            true

    private val mapper = { rs: java.sql.ResultSet, _: Int ->
        Booking(
            UUID.fromString(rs.getString("id")),
            UUID.fromString(rs.getString("user_id")),
            UUID.fromString(rs.getString("equipment_id")),
            rs.getTimestamp("starts_at").toInstant(),
            rs.getTimestamp("ends_at").toInstant(),
            rs.getString("purpose"),
            BookingStatus.valueOf(rs.getString("status")),
            rs.getTimestamp("created_at").toInstant(),
        )
    }
}
