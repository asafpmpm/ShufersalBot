package com.whatsappbot.core.service.registration.validation.impl;

import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

@Log4j2
@Component
@NoArgsConstructor
final class DateValidator {

    private static final Pattern DATE_PATTERN = Pattern.compile("^([0-2][0-9]|(3)[0-1])/(0[1-9]|1[0-2])/\\d{4}$");

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public boolean isValidDate(String dateString) {
        if (!DATE_PATTERN.matcher(dateString).matches()) {
            log.warn("Date has an invalid format: {}", dateString);
            return false;
        }

        try {
            LocalDate date = LocalDate.parse(dateString, DATE_FORMATTER);

            if (date.isAfter(LocalDate.now())) {
                log.warn("Future date cannot be applied - {}", date);
                return false;
            }

            int day = date.getDayOfMonth();
            int month = date.getMonthValue();
            int year = date.getYear();

            if (!isValidDayMonth(day, month, year)) {
                log.warn("Month is invalid - {}", month);
                return false;
            }

            return true;

        } catch (DateTimeParseException e) {
            log.warn("Unable to parse date {}", dateString);
            return false;
        }
    }

    private static boolean isValidDayMonth(int day, int month, int year) {
        if (month == 2) {
            if (isLeapYear(year)) {
                return day <= 29;
            } else {
                return day <= 28;
            }
        } else if (month == 4 || month == 6 || month == 9 || month == 11) {
            return day <= 30;
        } else {
            return day <= 31;
        }
    }

    private static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }
}
