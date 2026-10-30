
package football_shop_backend;

import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConnectionCheck implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseConnectionCheck(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        Map<String, Object> result = jdbcTemplate.queryForMap(
            "SELECT DB_NAME() AS databaseName, "
            + "@@SERVERNAME AS serverName"
        );

        System.out.println("===== DATABASE CONNECTION TEST =====");
        System.out.println("Database: " + result.get("databaseName"));
        System.out.println("Server: " + result.get("serverName"));
        System.out.println("KET NOI SQL SERVER THANH CONG!");
        System.out.println("====================================");
    }
}
