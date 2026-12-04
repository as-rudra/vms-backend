package vms_backend.vms_backend.service;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vms_backend.vms_backend.dto.vehicle.CreateVehicleRequest;
import vms_backend.vms_backend.dto.vehicle.UpdateVehicleRequest;
import vms_backend.vms_backend.dto.vehicle.VehicleResponse;
import vms_backend.vms_backend.entity.Vehicle;
import vms_backend.vms_backend.exception.DuplicateVehicleNumberException;
import vms_backend.vms_backend.mapper.VehicleMapper;
import vms_backend.vms_backend.repository.VehicleRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehicleService - Duplicate Vehicle Number Rule")
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleService(vehicleRepository, new VehicleMapper());
    }

    @Test
    @DisplayName("Accepts a new unique Vehicle Number, normalizes it, and saves the vehicle")
    void acceptsNewUniqueVehicleNumber() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                " dha-1234 ",
                "Acme Logistics",
                "Truck",
                "Toyota",
                "Hilux",
                "ACTIVE"
        );

        when(vehicleRepository.existsByVehicleNumberIgnoreCase("DHA-1234")).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
            Vehicle saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        VehicleResponse response = vehicleService.create(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.vehicleNumber()).isEqualTo("DHA-1234");
        assertThat(response.company()).isEqualTo("Acme Logistics");
        assertThat(response.type()).isEqualTo("Truck");
        assertThat(response.brand()).isEqualTo("Toyota");
        assertThat(response.model()).isEqualTo("Hilux");
        assertThat(response.status()).isEqualTo("ACTIVE");
        verify(vehicleRepository).existsByVehicleNumberIgnoreCase("DHA-1234");
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Rejects an existing Vehicle Number with DuplicateVehicleNumberException")
    void rejectsExistingVehicleNumber() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "DHA-1234",
                "Acme Logistics",
                "Truck",
                "Toyota",
                "Hilux",
                "ACTIVE"
        );

        when(vehicleRepository.existsByVehicleNumberIgnoreCase("DHA-1234")).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.create(request))
                .isInstanceOf(DuplicateVehicleNumberException.class)
                .hasMessageContaining("DHA-1234")
                .extracting(ex -> ((DuplicateVehicleNumberException) ex).getVehicleNumber())
                .isEqualTo("DHA-1234");

        verify(vehicleRepository).existsByVehicleNumberIgnoreCase("DHA-1234");
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Rejects duplicate Vehicle Number regardless of leading/trailing spaces or casing")
    void rejectsDuplicateVehicleNumberIgnoringCaseAndWhitespace() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "  dha-1234  ",
                "Acme Logistics",
                "SUV",
                "Honda",
                "CR-V",
                "ACTIVE"
        );

        when(vehicleRepository.existsByVehicleNumberIgnoreCase("DHA-1234")).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.create(request))
                .isInstanceOf(DuplicateVehicleNumberException.class)
                .extracting(ex -> ((DuplicateVehicleNumberException) ex).getVehicleNumber())
                .isEqualTo("DHA-1234");

        verify(vehicleRepository).existsByVehicleNumberIgnoreCase("DHA-1234");
        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Rejects update when target Vehicle Number already belongs to another vehicle")
    void rejectsUpdateWithAnotherVehiclesNumber() {
        Vehicle existing = existingVehicle(1L, "DHA-1111");
        UpdateVehicleRequest request = new UpdateVehicleRequest(
                " dha-2222 ",
                "Acme Logistics",
                "Truck",
                "Toyota",
                "Hilux",
                "ACTIVE"
        );

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vehicleRepository.existsByVehicleNumberIgnoreCaseAndIdNot("DHA-2222", 1L)).thenReturn(true);

        assertThatThrownBy(() -> vehicleService.update(1L, request))
                .isInstanceOf(DuplicateVehicleNumberException.class)
                .hasMessageContaining("DHA-2222");

        verify(vehicleRepository, never()).save(any(Vehicle.class));
    }

    @Test
    @DisplayName("Allows update when keeping the same Vehicle Number or changing to a new unique one")
    void allowsUpdateWhenVehicleNumberIsUnchangedOrUnique() {
        Vehicle existing = existingVehicle(1L, "DHA-1111");
        UpdateVehicleRequest request = new UpdateVehicleRequest(
                "dha-9999",
                "Acme Logistics",
                "Van",
                "Ford",
                "Transit",
                "MAINTENANCE"
        );

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vehicleRepository.existsByVehicleNumberIgnoreCaseAndIdNot("DHA-9999", 1L)).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VehicleResponse response = vehicleService.update(1L, request);

        assertThat(response.vehicleNumber()).isEqualTo("DHA-9999");
        assertThat(response.status()).isEqualTo("MAINTENANCE");
        verify(vehicleRepository).existsByVehicleNumberIgnoreCaseAndIdNot("DHA-9999", 1L);
        verify(vehicleRepository).save(existing);
    }

    private Vehicle existingVehicle(Long id, String vehicleNumber) {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setVehicleNumber(vehicleNumber);
        vehicle.setCompany("Acme Logistics");
        vehicle.setType("Truck");
        vehicle.setBrand("Toyota");
        vehicle.setModel("Hilux");
        vehicle.setStatus("ACTIVE");
        return vehicle;
    }
}
