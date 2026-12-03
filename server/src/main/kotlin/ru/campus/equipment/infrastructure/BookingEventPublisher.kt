package ru.campus.equipment.infrastructure

import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import ru.campus.equipment.domain.Booking

@Component
class BookingEventPublisher(
    private val kafka: KafkaTemplate<String, String>,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun approved(booking: Booking) {
        val payload = "{\"bookingId\":\"${booking.id}\",\"equipmentId\":\"${booking.equipmentId}\",\"status\":\"${booking.status}\"}"
        kafka.send("booking-events", booking.id.toString(), payload).whenComplete { _, error ->
            if (error != null) {
                logger.error("Failed to publish booking event {}", booking.id, error)
            }
        }
    }
}
