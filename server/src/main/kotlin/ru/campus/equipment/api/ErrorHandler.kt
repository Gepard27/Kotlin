package ru.campus.equipment.api

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import ru.campus.equipment.application.ApplicationException
import org.springframework.web.bind.annotation.ExceptionHandler as SpringExceptionHandler

@RestControllerAdvice
class ErrorHandler {
    @ExceptionHandler(ApplicationException::class)
    fun handle(error: ApplicationException): ResponseEntity<Map<String, String>> =
        ResponseEntity.status(error.status).body(
            mapOf("code" to error.code, "message" to error.message),
        )

    @SpringExceptionHandler(Exception::class)
    fun handleUnexpected(): ResponseEntity<Map<String, String>> =
        ResponseEntity.internalServerError().body(
            mapOf(
                "code" to "INTERNAL_ERROR",
                "message" to "Unexpected server error",
            ),
        )
}
