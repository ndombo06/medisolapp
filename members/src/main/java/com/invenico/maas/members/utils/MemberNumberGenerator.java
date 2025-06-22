package com.invenico.maas.members.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MemberNumberGenerator {

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static String generateMemberNumber(Long id, String type) {
        if ("Member".equals(type))
            return LocalDate.now().format(formatter) + String.format("%06d", id);
        else
            return "01" + String.format("%06d", id);
    }
}
