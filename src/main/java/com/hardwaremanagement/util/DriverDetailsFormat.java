package com.hardwaremanagement.util;

import java.util.Locale;

/**
 * Normalizes driver license and vehicle plate for validation and storage.
 * License: digits only, 10 characters after normalization.
 * Plate: {@code AB-1234} or {@code ABC-1234} (letters uppercased, hyphen inserted when missing).
 */
public final class DriverDetailsFormat {

    private DriverDetailsFormat() {
    }

    /**
     * Strips all non-digits. Use before validating exactly 10 digits.
     */
    public static String normalizeLicenseNumber(String input) {
        if (input == null) {
            return null;
        }
        if (input.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(input.length());
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Keeps only letters and digits, uppercases letters, then formats as {@code LL-####} or {@code LLL-####} when
     * the value matches that shape (e.g. {@code ab-1234}, {@code ab 1234}, {@code AB1234}).
     */
    public static String normalizeVehiclePlate(String input) {
        if (input == null) {
            return null;
        }
        if (input.isBlank()) {
            return "";
        }
        String t = input.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
        if (t.length() < 6) {
            return t;
        }
        if (t.matches("[A-Z]{2,3}[0-9]{4}")) {
            return t.replaceFirst("([A-Z]{2,3})([0-9]{4})", "$1-$2");
        }
        return t;
    }
}
