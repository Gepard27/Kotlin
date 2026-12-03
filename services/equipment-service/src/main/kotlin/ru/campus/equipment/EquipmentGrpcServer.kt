package ru.campus.equipment

import io.grpc.Server
import io.grpc.ServerBuilder
import io.grpc.stub.StreamObserver
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.SmartLifecycle
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import ru.campus.equipment.grpc.AvailabilityRequest
import ru.campus.equipment.grpc.AvailabilityResponse
import ru.campus.equipment.grpc.EquipmentServiceGrpc
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

@Component
class EquipmentGrpcServer(
    private val jdbc: JdbcTemplate,
    @Value("\${equipment.grpc.port}") private val port: Int,
) : SmartLifecycle {
    private val running = AtomicBoolean(false)
    private val server: Server = ServerBuilder.forPort(port).addService(AvailabilityService(jdbc)).build()

    override fun start() {
        server.start()
        running.set(true)
    }

    override fun stop() {
        stop(Runnable {})
    }

    override fun stop(callback: Runnable) {
        server.shutdown()
        server.awaitTermination()
        running.set(false)
        callback.run()
    }

    override fun isRunning(): Boolean = running.get()

    override fun isAutoStartup(): Boolean = true

    override fun getPhase(): Int = Integer.MAX_VALUE
}

private class AvailabilityService(
    private val jdbc: JdbcTemplate,
) : EquipmentServiceGrpc.EquipmentServiceImplBase() {
    override fun checkAvailability(
        request: AvailabilityRequest,
        responseObserver: StreamObserver<AvailabilityResponse>,
    ) {
        val status =
            try {
                jdbc.queryForObject("SELECT status FROM equipment WHERE id = ?", String::class.java, UUID.fromString(request.equipmentId))
            } catch (_: Exception) {
                null
            }
        responseObserver.onNext(
            AvailabilityResponse
                .newBuilder()
                .setAvailable(status == "ACTIVE")
                .setStatus(status ?: "NOT_FOUND")
                .build(),
        )
        responseObserver.onCompleted()
    }
}
