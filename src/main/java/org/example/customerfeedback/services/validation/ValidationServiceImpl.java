package org.example.customerfeedback.services.validation;

import jakarta.validation.*;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validează entitățile conform regulilor de business.
 * 
 * Exemple de validări:
 * - Email valid
 * - Număr telefon în format corect
 * - Lungimi minime/maxime pentru câmpuri text
 * - Date în trecut/prezent
 */
@Service
public class ValidationServiceImpl implements ValidationService {

    private final Validator validator;

    public ValidationServiceImpl() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    @Override
    public <T> Set<ConstraintViolation<T>> validate(T entity) {
        return validator.validate(entity);
    }

    @Override
    public <T> boolean isValid(T entity) {
        return validate(entity).isEmpty();
    }

    @Override
    public <T> String getValidationErrors(T entity) {
        Set<ConstraintViolation<T>> violations = validate(entity);
        if (violations.isEmpty()) {
            return "";
        }
        return violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
    }
}
