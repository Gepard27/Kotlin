package ru.campus.equipment.application

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.campus.equipment.domain.Equipment
import ru.campus.equipment.domain.EquipmentStatus
import ru.campus.equipment.infrastructure.EquipmentStore
import ru.campus.equipment.infrastructure.UserStore
import java.util.UUID

@Service
class EquipmentService(
    private val store: EquipmentStore,
    private val users: UserStore,
) {
    @Transactional(readOnly = true)
    fun list(): List<Equipment> = store.findAll()

    @Transactional
    fun create(
        apiKey: String,
        inventoryNumber: String,
        name: String,
        category: String,
        location: String,
    ): Equipment {
        val user = users.findByApiKey(apiKey) ?: throw ApplicationException(401, "UNAUTHORIZED", "Invalid API key")
        if (user.role.name == "USER") throw ApplicationException(403, "FORBIDDEN", "Staff role is required")
        requireText(inventoryNumber, "inventoryNumber", 64)
        requireText(name, "name", 160)
        requireText(category, "category", 80)
        requireText(location, "location", 160)
        if (store.findByInventoryNumber(inventoryNumber) !=
            null
        ) {
            throw ApplicationException(409, "DUPLICATE_INVENTORY_NUMBER", "Inventory number already exists")
        }
        val equipment = Equipment(UUID.randomUUID(), inventoryNumber, name, category, location, EquipmentStatus.ACTIVE)
        store.insert(equipment)
        return equipment
    }

    private fun requireText(
        value: String,
        field: String,
        max: Int,
    ) {
        if (value.isBlank() || value.length > max) throw ApplicationException(400, "INVALID_$field", "Invalid $field")
    }
}
