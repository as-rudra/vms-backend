package vms_backend.vms_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import vms_backend.vms_backend.entity.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    boolean existsByVehicleNumberIgnoreCase(String vehicleNumber);

    boolean existsByVehicleNumberIgnoreCaseAndIdNot(String vehicleNumber, Long id);

    Optional<Vehicle> findByVehicleNumberIgnoreCase(String vehicleNumber);
}

