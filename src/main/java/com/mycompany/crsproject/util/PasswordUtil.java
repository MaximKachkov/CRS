package com.mycompany.crsproject.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password cannot be null"); // enforce non-null inputs
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256"); // hashing algorithm
            byte[] hashBytes = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8)); // hash raw bytes
            return bytesToHex(hashBytes); // store hash as hex string
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (storedHash == null) {
            return false; // can't verify if no stored hash exists
        }
        String hashOfInput = hashPassword(plainPassword); // hash the provided password
        return storedHash.equals(hashOfInput); // compare hashes
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b); // convert each byte to 2 hex chars
            if (hex.length() == 1) {
                result.append('0');
            }
            result.append(hex);
        }
        return result.toString();
    }
}
