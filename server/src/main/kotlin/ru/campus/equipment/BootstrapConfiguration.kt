package ru.campus.equipment

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.env.Environment
import org.springframework.jdbc.core.JdbcTemplate
import ru.campus.equipment.domain.Role
import java.util.UUID

@Configuration
class BootstrapConfiguration {
    @Bean
    fun administrator(
        jdbc: JdbcTemplate,
        environment: Environment,
    ): CommandLineRunner =
        CommandLineRunner {
            val email = environment.getProperty("BOOTSTRAP_ADMIN_EMAIL", "admin@campus.local")
            val key = environment.getProperty("BOOTSTRAP_ADMIN_KEY") ?: error("BOOTSTRAP_ADMIN_KEY is required")
            val name = environment.getProperty("BOOTSTRAP_ADMIN_NAME", "Administrator")
            val count = jdbc.queryForObject("SELECT COUNT(*) FROM app_user WHERE email = ?", Int::class.java, email) ?: 0
            if (count ==
                0
            ) {
                jdbc.update(
                    "INSERT INTO app_user(id,name,email,role,api_key) VALUES (?,?,?,?,?)",
                    UUID.randomUUID(),
                    name,
                    email,
                    Role.ADMIN.name,
                    key,
                )
            }
        }
}
