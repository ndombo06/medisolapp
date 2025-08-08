package com.invenico.maas.members.utils;

import java.util.UUID;

public class ReferenceGenerator {
    public static String generate() {
        return "FB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
