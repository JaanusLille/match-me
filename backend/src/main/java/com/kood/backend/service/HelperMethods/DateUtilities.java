package com.kood.backend.service.HelperMethods;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Component;

@Component
public class DateUtilities {

    private static boolean validateBirthdate(String birthDate) {
        if (birthDate == null || birthDate.isEmpty()) {
            throw new IllegalArgumentException("Birthdate is required.");
        }

        try {
            LocalDate convertedDate = convertToLocalDate(birthDate);

            // Check if the birthdate is in the future
            if (convertedDate.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Birthdate cannot be in the future.");
            }

            // Check if the year is within a reasonable range
            if (convertedDate.getYear() < 1900) {
                throw new IllegalArgumentException("Birthdate year must be after 1900.");
            }
            return true;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid birthdate format. Please use 'yyyy-MM-dd' (year-month-day) where the month cannot be more than 12 and the longest month has 31 days.");
        }
    }

    public static LocalDate convertToLocalDate(String birthDate) {
        // These still need error and validation checks
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate date = LocalDate.parse(birthDate, formatter);
        return date;
    }

    public static LocalDateTime convertToLocalDateTime(String timestamp) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime date = LocalDateTime.parse(timestamp, formatter);
        return date;
    }

    public static String convertDateToString(LocalDate timestampDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String date = timestampDate.format(formatter);
        return date;
    }

    public static String convertDateTimeToString(LocalDateTime timestampDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String date = timestampDate.format(formatter);
        return date;
    }
}
