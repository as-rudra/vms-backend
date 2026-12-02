package vms_backend.vms_backend.mapper;

import java.util.Locale;

import org.springframework.stereotype.Component;
import vms_backend.vms_backend.dto.vehicle.CreateVehicleRequest;
import vms_backend.vms_backend.dto.vehicle.UpdateVehicleRequest;
import vms_backend.vms_backend.dto.vehicle.VehicleResponse;
import vms_backend.vms_backend.entity.Vehicle;

@Component
public class VehicleMapper {

    public Vehicle toEntity(CreateVehicleRequest request) {
        Vehicle vehicle = new Vehicle();
        vehicle.setVehicleNumber(normalizeVehicleNumber(request.vehicleNumber()));
        vehicle.setCompany(request.company().trim());
        vehicle.setType(request.type().trim());
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setStatus(request.status().trim());
        return vehicle;
    }

    public void updateEntity(Vehicle vehicle, UpdateVehicleRequest request) {
        vehicle.setVehicleNumber(normalizeVehicleNumber(request.vehicleNumber()));
        vehicle.setCompany(request.company().trim());
        vehicle.setType(request.type().trim());
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setStatus(request.status().trim());
    }

    public VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getVehicleNumber(),
                vehicle.getCompany(),
                vehicle.getType(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getStatus(),
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt()
        );
    }

    public String normalizeVehicleNumber(String vehicleNumber) {
        return vehicleNumber == null ? null : vehicleNumber.trim().toUpperCase(Locale.ROOT);
    }
}

