package vms_backend.vms_backend.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import vms_backend.vms_backend.dto.health.DatabaseHealthResponse;
import vms_backend.vms_backend.dto.health.HealthResponse;
import vms_backend.vms_backend.repository.DatabaseHealthRepository;

@Service
public class HealthService {

    private final DatabaseHealthRepository databaseHealthRepository;
    private final String applicationName;

    public HealthService(
            DatabaseHealthRepository databaseHealthRepository,
            @Value("${spring.application.name:vms-backend}") String applicationName
    ) {
        this.databaseHealthRepository = databaseHealthRepository;
        this.applicationName = applicationName;
    }

    public HealthResponse getHealth() {
        DatabaseHealthResponse databaseHealth = databaseHealthRepository.checkDatabaseHealth();
        String overallStatus = "UP".equals(databaseHealth.status()) ? "UP" : "DOWN";
        return new HealthResponse(
                overallStatus,
                applicationName,
                Instant.now(),
                databaseHealth
        );
    }
}

