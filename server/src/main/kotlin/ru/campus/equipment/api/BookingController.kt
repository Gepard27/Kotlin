package ru.campus.equipment.api

import org.springframework.web.bind.annotation.*
import ru.campus.equipment.application.BookingService
import java.util.UUID

@RestController
@RequestMapping("/api/bookings")
class BookingController(private val service: BookingService) {
    @GetMapping fun list(@RequestHeader("Authorization") authorization: String) = service.list(key(authorization)).map(::bookingResponse)
    @PostMapping fun create(@RequestHeader("Authorization") authorization: String, @RequestBody request: BookingRequest) = bookingResponse(service.create(key(authorization),request.equipmentId,request.startsAt,request.endsAt,request.purpose))
    @PostMapping("/{id}/approve") fun approve(@RequestHeader("Authorization") authorization: String, @PathVariable id: UUID) = bookingResponse(service.approve(key(authorization),id))
    private fun key(header: String): String = header.removePrefix("Bearer ").trim()
}

