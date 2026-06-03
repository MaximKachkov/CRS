package com.mycompany.crsproject.util;

import java.util.regex.Pattern;

public final class EmailValidatorUtil {

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"); // simple email pattern

    private EmailValidatorUtil() {}

    public static boolean isValid(String email) {
        if (email == null) return false;
        String e = email.trim();
        if (e.isEmpty()) return false;
        return EMAIL.matcher(e).matches(); // regex-based validation
    }
}
