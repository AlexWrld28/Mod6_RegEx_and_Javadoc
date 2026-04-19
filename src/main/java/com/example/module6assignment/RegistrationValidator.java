package com.example.module6assignment;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RegistrationValidator {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z' -]{1,24}$");
    private static final Pattern FARMINGDALE_EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@farmingdale\\.edu$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DATE_OF_BIRTH_PATTERN = Pattern.compile("^(0[1-9]|1[0-2])/(0[1-9]|[12]\\d|3[01])/(\\d{4})$");
    private static final Pattern ZIP_CODE_PATTERN = Pattern.compile("^\\d{5}$");

    private RegistrationValidator() {
    }

    public static boolean isValidName(String value) {
        return value != null && NAME_PATTERN.matcher(value.trim()).matches();
    }

    public static boolean isValidFarmingdaleEmail(String value) {
        return value != null && FARMINGDALE_EMAIL_PATTERN.matcher(value.trim()).matches();
    }

    /**
     * Validates a date string formatted as MM/DD/YYYY and confirms it is a real calendar date.
     *
     * @param value the raw date string entered by the user
     * @return true when the value matches MM/DD/YYYY and represents an actual date
     * @see LocalDate#of(int, int, int)
     */
    public static boolean isValidDateOfBirth(String value) {
        if (value == null) {
            return false;
        }

        Matcher matcher = DATE_OF_BIRTH_PATTERN.matcher(value.trim());
        if (!matcher.matches()) {
            return false;
        }

        try {
            int month = Integer.parseInt(matcher.group(1));
            int day = Integer.parseInt(matcher.group(2));
            int year = Integer.parseInt(matcher.group(3));
            LocalDate.of(year, month, day);
            return true;
        } catch (DateTimeException exception) {
            return false;
        }
    }

    public static boolean isValidZipCode(String value) {
        return value != null && ZIP_CODE_PATTERN.matcher(value.trim()).matches();
    }
}
