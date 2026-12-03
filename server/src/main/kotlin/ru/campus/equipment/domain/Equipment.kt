package ru.campus.equipment.domain

import java.util.UUID

data class Equipment(
    val id: UUID,
    val inventoryNumber: String,
    val name: String,
    val category: String,
    val location: String,
    val status: EquipmentStatus,
)
