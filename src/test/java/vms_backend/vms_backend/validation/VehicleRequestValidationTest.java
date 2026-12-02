package vms_backend.vms_backend.validation;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import vms_backend.vms_backend.dto.vehicle.CreateVehicleRequest;

import static org.assertj.core.api.Assertions.assertThat;

class VehicleRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void validRequestHasNoViolations() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "DHA-1234",
                "Acme Logistics",
                "Truck",
                "Toyota",
                "Hilux",
                "ACTIVE"
        );

        Set<ConstraintViolation<CreateVehicleRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void invalidVehicleNumberAndBlankFieldsFailValidation() {
        CreateVehicleRequest request = new CreateVehicleRequest(
                "!@#",
                "",
                " ",
                "Toyota",
                "Hilux",
                ""
        );

        Set<ConstraintViolation<CreateVehicleRequest>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("vehicleNumber", "company", "type", "status");
    }
}

