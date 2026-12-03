package ru.campus.equipment.application

class ApplicationException(
    val status: Int,
    val code: String,
    override val message: String,
) : RuntimeException(message)
