package vms_backend.vms_backend.dto.vehicle;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import vms_backend.vms_backend.validation.ValidVehicleNumber;

public record UpdateVehicleRequest(
        @NotBlank(message = "Vehicle number is required")
        @ValidVehicleNumber
        String vehicleNumber,

        @NotBlank(message = "Company is required")
        @Size(max = 100, message = "Company cannot exceed 100 characters")
        String company,

        @NotBlank(message = "Type is required")
        @Size(max = 50, message = "Type cannot exceed 50 characters")
        String type,

        @NotBlank(message = "Brand is required")
        @Size(max = 50, message = "Brand cannot exceed 50 characters")
        String brand,

        @NotBlank(message = "Model is required")
        @Size(max = 50, message = "Model cannot exceed 50 characters")
        String model,

        @NotBlank(message = "Status is required")
        @Size(max = 30, message = "Status cannot exceed 30 characters")
        String status
) {
}

