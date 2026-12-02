package vms_backend.vms_backend.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = VehicleNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidVehicleNumber {

    String message() default "Vehicle number must be 2 to 50 characters using letters, digits, spaces, hyphens, or slashes";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

