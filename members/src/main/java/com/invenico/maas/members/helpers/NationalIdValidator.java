package com.invenico.maas.members.helpers;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class NationalIdValidator implements ConstraintValidator<NationalId, String> {

    /**
     * Pattern explanation:
     * ^           : start of string
     * \d{2}       : 2 digits
     * -           : hyphen
     * \d{6,8}     : 6 to 8 digits
     * [A-Z]       : 1 uppercase letter
     * \d{2}       : last 2 digits
     * $           : end of string
     */
    private static final Pattern ZIM_ID_PATTERN =
            Pattern.compile("^\\d{2}-\\d{6,8}[A-Z]\\d{2}$", Pattern.CASE_INSENSITIVE);

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }

        return ZIM_ID_PATTERN.matcher(value.trim()).matches();
    }
}
