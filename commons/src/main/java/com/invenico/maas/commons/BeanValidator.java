package com.invenico.maas.commons;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import jakarta.validation.*;
import java.util.HashSet;
import java.util.Set;

public class BeanValidator {
    public static <T> void validate(T t) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        Set<ConstraintViolation<T>> violations = validator.validate(t);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(new HashSet<ConstraintViolation<?>>(violations));
        }
    }

    public static void validate(boolean decision, String errorMessage) {
        if (decision) {
            throw new InvalidRequestException(errorMessage);
        }
    }
}
