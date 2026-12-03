package ru.campus.equipment.infrastructure

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import ru.campus.equipment.domain.Role
import ru.campus.equipment.domain.User
import java.util.UUID

@Repository
class UserStore(
    private val jdbc: JdbcTemplate,
) {
    fun findByApiKey(apiKey: String): User? =
        jdbc
            .query(
                "SELECT * FROM app_user WHERE api_key = ?",
                { rs, _ ->
                    User(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("name"),
                        rs.getString("email"),
                        Role.valueOf(rs.getString("role")),
                        rs.getString("api_key"),
                    )
                },
                apiKey,
            ).firstOrNull()
}
