package ru.campus.equipment

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.concurrent.CountDownLatch

@Configuration
class KeepAliveConfiguration {
    @Bean
    fun keepAlive(): CommandLineRunner = CommandLineRunner { CountDownLatch(1).await() }
}
