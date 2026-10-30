
package football_shop_backend.controller;

import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/health")
    public Map<String, Object> healthCheck() {
        String databaseName = jdbcTemplate.queryForObject(
            "SELECT DB_NAME()", String.class
        );

        return Map.of(
            "status", "UP",
            "application", "football-shop-backend",
            "database", databaseName
        );
    }
}
