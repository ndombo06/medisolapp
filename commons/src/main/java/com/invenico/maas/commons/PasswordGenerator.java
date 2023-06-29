package com.invenico.maas.commons;

import java.util.UUID;


public final class PasswordGenerator {

    public static String generatePassword(int passwordLength) {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replace("-", "")
                .substring(0, passwordLength)
                .toUpperCase();

    }

}
