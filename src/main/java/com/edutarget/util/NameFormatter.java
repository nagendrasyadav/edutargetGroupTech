package com.edutarget.util;

import com.edutarget.exception.BadRequestException;

public class NameFormatter {

    private static final String VALID_CHARS_REGEX = "^[A-Za-z ]+$";

    public static String formatFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name cannot be empty");
        }
        if (fullName.length() < 3 || fullName.length() > 50) {
            throw new BadRequestException("Full name must be between 3–50 characters");
        }

        // Reject if contains invalid characters
        if (!fullName.matches(VALID_CHARS_REGEX)) {
            throw new IllegalArgumentException("Full name contains invalid characters. Only alphabets and spaces are allowed.");
        }

        // Normalize: trim extra spaces and capitalize each word
        String[] parts = fullName.trim().toLowerCase().split("\\s+");
        StringBuilder formatted = new StringBuilder();

        for (String part : parts) {
            if (!part.isBlank()) {
                formatted.append(Character.toUpperCase(part.charAt(0)))
                        .append(part.substring(1))
                        .append(" ");
            }
        }

        return formatted.toString().trim();
    }
}

