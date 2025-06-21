package com.invenico.maas.commons;

import java.util.Random;
import java.util.UUID;


public final class PasswordGenerator {

    public static String generatePassword(int passwordLength) {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replace("-", "")
                .substring(0, passwordLength)
                .toUpperCase();
    }

    public static String generateMemberPassword() {
        Random random = new Random();
        int pin = 1000 + random.nextInt(9000); // Generates a number between 1000 and 9999
        return String.valueOf(pin);
    }

}
