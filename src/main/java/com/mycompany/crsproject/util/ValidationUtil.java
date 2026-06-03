package com.mycompany.crsproject.util;

public final class ValidationUtil {

    private ValidationUtil() {}

    public static String requireNonBlank(String v, String fieldName) {
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required"); // fail fast on missing mandatory fields
        }
        return v.trim();
    }

    public static int requireMin(int value, int min, String fieldName) {
        if (value < min) {
            throw new IllegalArgumentException(fieldName + " must be >= " + min); // enforce minimum integer constraint
        }
        return value;
    }

    public static double requireRange(double value, double minExclusive, double maxInclusive, String fieldName) {
        if (!(value > minExclusive && value <= maxInclusive)) {
            throw new IllegalArgumentException(fieldName + " must be > " + minExclusive + " and <= " + maxInclusive);
        }
        return value;
    }

    public static String requireValidEmailOrBlank(String email, String fieldName) {
        if (email == null) return "";
        String e = email.trim();
        if (e.isEmpty()) return "";
        if (!EmailValidatorUtil.isValid(e)) {
            throw new IllegalArgumentException("Invalid " + fieldName + " format: " + e); // include the bad value
        }
        return e;
    }
}
