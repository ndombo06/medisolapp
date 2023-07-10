package com.invenico.maas.members.utils;

public class MemberNumberGenerator {

    public static String generateMemberNumber(Long id, String type) {
        if ("Member".equals(type))
            return "00" + String.format("%04d", id);
        else
            return "01" + String.format("%04d", id);
    }
}
