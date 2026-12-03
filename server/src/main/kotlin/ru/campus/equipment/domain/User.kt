package ru.campus.equipment.domain

import java.util.UUID

data class User(
    val id: UUID,
    val name: String,
    val email: String,
    val role: Role,
    val apiKey: String,
)
