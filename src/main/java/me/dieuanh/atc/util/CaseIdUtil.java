package me.dieuanh.atc.util;

import java.util.UUID;

public final class CaseIdUtil {
    private CaseIdUtil() {}

    /** Generate a case ID like "ATC-A1B2C3D4". */
    public static String generate() {
        String hex = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "ATC-" + hex;
    }
}
