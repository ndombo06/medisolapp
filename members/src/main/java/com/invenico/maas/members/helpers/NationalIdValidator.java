package com.invenico.maas.members.helpers;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class NationalIdValidator implements ConstraintValidator<NationalId, String> {

    /**
     * Pattern explanation:
     * \d{6,8}     : 8 to 10 digits
     * [A-Z]       : 1 uppercase letter
     * \d{2}       : last 2 digits
     * $           : end of string
     */
    private static final Pattern ZIM_ID_PATTERN =
            Pattern.compile("^\\d{8,10}[A-Z]\\d{2}$", Pattern.CASE_INSENSITIVE);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }

        return ZIM_ID_PATTERN.matcher(value.trim()).matches();
    }
}
