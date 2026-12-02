package vms_backend.vms_backend.validation;

import java.util.Locale;
import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VehicleNumberValidator implements ConstraintValidator<ValidVehicleNumber, String> {

    private static final Pattern VEHICLE_NUMBER_PATTERN =
            Pattern.compile("^[A-Z0-9][A-Z0-9\\s/-]{0,48}[A-Z0-9]$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // @NotBlank enforces presence
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return VEHICLE_NUMBER_PATTERN.matcher(normalized).matches();
    }
}

