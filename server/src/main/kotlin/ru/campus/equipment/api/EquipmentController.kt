package ru.campus.equipment.api

import org.springframework.web.bind.annotation.*
import ru.campus.equipment.application.EquipmentService

@RestController
@RequestMapping("/api/equipment")
class EquipmentController(private val service: EquipmentService) {
    @GetMapping fun list() = service.list().map(::equipmentResponse)
    @PostMapping fun create(@RequestHeader("Authorization") authorization: String, @RequestBody request: EquipmentRequest) = equipmentResponse(service.create(authorization.removePrefix("Bearer ").trim(), request.inventoryNumber,request.name,request.category,request.location))
}

