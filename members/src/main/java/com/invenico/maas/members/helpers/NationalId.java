package com.invenico.maas.members.helpers;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = NationalIdValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface NationalId {
    String message() default "Invalid National ID (e.g., 08-1234567Q53)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
