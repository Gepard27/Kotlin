package ru.campus.equipment.infrastructure

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import ru.campus.equipment.domain.Equipment
import ru.campus.equipment.domain.EquipmentStatus
import java.util.UUID

@Repository
class EquipmentStore(
    private val jdbc: JdbcTemplate,
) {
    fun findAll(): List<Equipment> = jdbc.query("SELECT * FROM equipment ORDER BY name", mapper)

    fun findById(id: UUID): Equipment? = jdbc.query("SELECT * FROM equipment WHERE id = ?", mapper, id).firstOrNull()

    fun findByInventoryNumber(number: String): Equipment? =
        jdbc.query("SELECT * FROM equipment WHERE inventory_number = ?", mapper, number).firstOrNull()

    fun insert(item: Equipment) {
        jdbc.update(
            "INSERT INTO equipment(id, inventory_number, name, category, location, status) VALUES (?, ?, ?, ?, ?, ?)",
            item.id,
            item.inventoryNumber,
            item.name,
            item.category,
            item.location,
            item.status.name,
        )
    }

    private val mapper = { rs: java.sql.ResultSet, _: Int ->
        Equipment(
            UUID.fromString(rs.getString("id")),
            rs.getString("inventory_number"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getString("location"),
            EquipmentStatus.valueOf(rs.getString("status")),
        )
    }
}
