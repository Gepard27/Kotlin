package ru.campus.equipment.infrastructure

import io.grpc.ManagedChannelBuilder
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import ru.campus.equipment.grpc.AvailabilityRequest
import ru.campus.equipment.grpc.EquipmentServiceGrpc
import java.util.UUID
import java.util.concurrent.TimeUnit

@Component
class EquipmentGrpcClient(
    @Value("\${EQUIPMENT_GRPC_HOST:equipment-service}") host: String,
    @Value("\${EQUIPMENT_GRPC_PORT:9090}") port: Int,
) : AutoCloseable {
    private val channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build()
    private val client = EquipmentServiceGrpc.newBlockingStub(channel)

    fun check(id: UUID): Boolean =
        client
            .withDeadlineAfter(2, TimeUnit.SECONDS)
            .checkAvailability(AvailabilityRequest.newBuilder().setEquipmentId(id.toString()).build())
            .available

    override fun close() {
        channel.shutdownNow()
    }
}
