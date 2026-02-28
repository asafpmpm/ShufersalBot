package com.whatsappbot.core.service.registration.validation;

public interface RegistrationValidationService {
    boolean isFirstNameValid(String firstName);

    boolean isLastNameValid(String lastName);

    boolean isDateValid(String date);

    boolean isNumberValid(String number);

    boolean isCartIdValid(String cartId);

    boolean isEmailValid(String email);

    boolean isPasswordValid(String password);
}
