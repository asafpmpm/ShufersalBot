package com.whatsappbot.core.service.registration.validation.impl;

import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@NoArgsConstructor
final class PasswordValidator {

    private static final String LENGTH_PATTERN = "^.{8,16}$";

    private static boolean hasNoMoreThanTwoConsecutiveIdenticalChars(String password) {
        for (int i = 0; i < password.length() - 2; i++) {
            if (password.charAt(i) == password.charAt(i + 1) && password.charAt(i + 1) == password.charAt(i + 2)) {
                return false;
            }
        }
        return true;
    }

    public boolean isValidPassword(String password) {
        if (!password.matches(LENGTH_PATTERN)) {
            log.warn("Password does not match length pattern");
            return false;
        }

        if (!hasNoMoreThanTwoConsecutiveIdenticalChars(password)) {
            log.warn("Password contains more than two similar characters in a row");
            return false;
        }

        return true;
    }
}
