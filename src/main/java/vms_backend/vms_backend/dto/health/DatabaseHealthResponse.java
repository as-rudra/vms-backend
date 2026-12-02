package vms_backend.vms_backend.dto.health;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DatabaseHealthResponse(
        String status,
        String product,
        String version,
        String details
) {
    public static DatabaseHealthResponse up(String product, String version) {
        return new DatabaseHealthResponse("UP", product, version, null);
    }

    public static DatabaseHealthResponse down(String details) {
        return new DatabaseHealthResponse("DOWN", null, null, details);
    }
}

