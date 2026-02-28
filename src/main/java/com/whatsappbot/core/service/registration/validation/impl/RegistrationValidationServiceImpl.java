package com.whatsappbot.core.service.registration.validation.impl;

import com.whatsappbot.core.service.registration.validation.RegistrationValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.stereotype.Service;

@Log4j2
@Service
@RequiredArgsConstructor
final class RegistrationValidationServiceImpl implements RegistrationValidationService {

    private final DateValidator dateValidator;

    private final PasswordValidator passwordValidator;

    private static final String MOBILE_NUMBER_PATTERN = "^0\\d{9}$";

    private static final String PASSPORT_PATTERN = "^\\d{9}$";

    @Override
    public boolean isFirstNameValid(final String firstName) {
        return StringUtils.isNotBlank(firstName) && firstName.length() <= 24 && firstName.length() > 1;
    }

    @Override
    public boolean isLastNameValid(final String lastName) {
        return StringUtils.isNotBlank(lastName) && lastName.length() <= 24 && lastName.length() > 1;
    }

    @Override
    public boolean isDateValid(final String date) {
        if (StringUtils.isBlank(date)) {
            log.info("Date is blank");
            return false;
        }
        return dateValidator.isValidDate(date);
    }

    @Override
    public boolean isNumberValid(final String number) {
        if (StringUtils.isBlank(number)) {
            log.info("Number is blank");
            return false;
        }
        return number.matches(MOBILE_NUMBER_PATTERN);
    }

    @Override
    public boolean isCartIdValid(final String cartId) {
        if (StringUtils.isBlank(cartId)) {
            log.info("Cart id is blank");
            return false;
        }
        return cartId.matches(PASSPORT_PATTERN);
    }

    @Override
    public boolean isEmailValid(final String email) {
        EmailValidator emailValidator = EmailValidator.getInstance();
        boolean valid = emailValidator.isValid(email);
        log.info("Email - {} is valid - {}", email, valid);
        return valid;
    }

    @Override
    public boolean isPasswordValid(final String password) {
        if (StringUtils.isBlank(password)) {
            log.info("Password is blank");
            return false;
        }
        return passwordValidator.isValidPassword(password);
    }
}