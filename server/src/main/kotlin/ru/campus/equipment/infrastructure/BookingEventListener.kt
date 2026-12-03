package ru.campus.equipment.infrastructure

import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class BookingEventListener {
    private val logger = LoggerFactory.getLogger(javaClass)

    @KafkaListener(topics = ["booking-events"], groupId = "campus-equipment-audit")
    fun onBookingApproved(payload: String) {
        logger.info("Booking event received: {}", payload)
    }
}
