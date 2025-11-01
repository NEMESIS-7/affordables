package org.reynolds.uniaffordables.modules.config;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {
    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health/db-pool")
    public Map<String, Object> getPoolStats() {
        HikariDataSource hikariDS = (HikariDataSource) dataSource;
        HikariPoolMXBean poolProxy = hikariDS.getHikariPoolMXBean();

        return Map.of(
                "activeConnections", poolProxy.getActiveConnections(),
                "idleConnections", poolProxy.getIdleConnections(),
                "totalConnections", poolProxy.getTotalConnections(),
                "threadsAwaitingConnection", poolProxy.getThreadsAwaitingConnection()
        );
    }
}