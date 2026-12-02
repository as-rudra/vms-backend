package vms_backend.vms_backend.exception;

public record FieldValidationError(
        String field,
        String message
) {
}

