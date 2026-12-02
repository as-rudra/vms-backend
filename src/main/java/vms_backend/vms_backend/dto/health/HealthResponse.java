package vms_backend.vms_backend.dto.health;

import java.time.Instant;

public record HealthResponse(
        String status,
        String application,
        Instant timestamp,
        DatabaseHealthResponse database
) {
}

