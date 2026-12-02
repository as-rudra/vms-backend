package vms_backend.vms_backend.dto.vehicle;

import java.time.Instant;

public record VehicleResponse(
        Long id,
        String vehicleNumber,
        String company,
        String type,
        String brand,
        String model,
        String status,
        Instant createdAt,
        Instant updatedAt
) {
}

