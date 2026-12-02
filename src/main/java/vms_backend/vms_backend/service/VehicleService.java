package vms_backend.vms_backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vms_backend.vms_backend.dto.common.PagedResponse;
import vms_backend.vms_backend.dto.vehicle.CreateVehicleRequest;
import vms_backend.vms_backend.dto.vehicle.UpdateVehicleRequest;
import vms_backend.vms_backend.dto.vehicle.VehicleResponse;
import vms_backend.vms_backend.entity.Vehicle;
import vms_backend.vms_backend.exception.DuplicateVehicleNumberException;
import vms_backend.vms_backend.exception.ResourceNotFoundException;
import vms_backend.vms_backend.mapper.VehicleMapper;
import vms_backend.vms_backend.repository.VehicleRepository;

@Service
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;

    public VehicleService(VehicleRepository vehicleRepository, VehicleMapper vehicleMapper) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional
    public VehicleResponse create(CreateVehicleRequest request) {
        String normalizedVehicleNumber = vehicleMapper.normalizeVehicleNumber(request.vehicleNumber());
        if (vehicleRepository.existsByVehicleNumberIgnoreCase(normalizedVehicleNumber)) {
            throw new DuplicateVehicleNumberException(normalizedVehicleNumber);
        }

        Vehicle vehicle = vehicleMapper.toEntity(request);
        Vehicle saved = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(saved);
    }

    public VehicleResponse getById(Long id) {
        Vehicle vehicle = findVehicleOrThrow(id);
        return vehicleMapper.toResponse(vehicle);
    }

    public VehicleResponse getByVehicleNumber(String vehicleNumber) {
        String normalizedVehicleNumber = vehicleMapper.normalizeVehicleNumber(vehicleNumber);
        Vehicle vehicle = vehicleRepository.findByVehicleNumberIgnoreCase(normalizedVehicleNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicle not found with vehicleNumber: " + normalizedVehicleNumber
                ));
        return vehicleMapper.toResponse(vehicle);
    }

    public PagedResponse<VehicleResponse> getAll(Pageable pageable) {
        Page<VehicleResponse> page = vehicleRepository.findAll(pageable)
                .map(vehicleMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional
    public VehicleResponse update(Long id, UpdateVehicleRequest request) {
        Vehicle vehicle = findVehicleOrThrow(id);
        String normalizedVehicleNumber = vehicleMapper.normalizeVehicleNumber(request.vehicleNumber());

        if (vehicleRepository.existsByVehicleNumberIgnoreCaseAndIdNot(normalizedVehicleNumber, id)) {
            throw new DuplicateVehicleNumberException(normalizedVehicleNumber);
        }

        vehicleMapper.updateEntity(vehicle, request);
        Vehicle saved = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = findVehicleOrThrow(id);
        vehicleRepository.delete(vehicle);
    }

    private Vehicle findVehicleOrThrow(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
    }
}

