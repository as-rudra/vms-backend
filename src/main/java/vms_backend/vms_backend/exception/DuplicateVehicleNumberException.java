package vms_backend.vms_backend.exception;

public class DuplicateVehicleNumberException extends DuplicateResourceException {

    private final String vehicleNumber;

    public DuplicateVehicleNumberException(String vehicleNumber) {
        super("Vehicle with vehicleNumber '" + vehicleNumber + "' already exists");
        this.vehicleNumber = vehicleNumber;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }
}

