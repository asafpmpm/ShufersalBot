package com.whatsappbot.core.service.registration.handler;

import com.whatsappbot.core.service.registration.validation.RegistrationValidationService;
import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.entity.ShuferalUserData;
import com.whatsappbot.domain.enums.ProcessStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Log4j2
@Component
@RequiredArgsConstructor
public class RegistrationActionHandler {

    private final RegistrationValidationService registrationValidationService;

    private final UserDataDaoService userDataDaoService;

    public String processEmail(final String email, final ShuferalUserData userData) {
        checkArgs(email, userData, "Email cannot be null or empty");
        String message;
        boolean firstNameValid = registrationValidationService.isEmailValid(email);

        if (firstNameValid) {
            message = "אנא ספק את הסיסמה שלך.\n\nהסיסמה חייבת להיות לפחות 8 תווים ולכלול אות אחת ומספר אחד.\n\nלאחר מכן ייקח כמה דקות לרשום את החשבון שלך, אנא המתן להודעה ממני";
            userData.setProcessStatus(ProcessStatus.S_PENDING_PASSWORD);
            userData.setEmailAddress(email);
            userData.setContext(StringUtils.EMPTY);
            userDataDaoService.save(userData);
        } else {
            message = "כתובות דואר אלקטרוני חייבות להיות מורכבות מ-4 מרכיבים: הכתובת האזורית, @, שם הדומיין ומזהה שם הדומיין";
        }

        return message;
    }

    public String processPassword(final String password, final ShuferalUserData userData) {
        checkArgs(password, userData, "Password cannot be null or empty");
        String message;
        boolean passwordValid = registrationValidationService.isPasswordValid(password);

        if (passwordValid) {
            message = StringUtils.EMPTY;
            userData.setProcessStatus(ProcessStatus.S_PENDING);
            userData.setPassword(password);
            userDataDaoService.save(userData);
        } else {
            message = "הסיסמה חייבת להיות לפחות 8 תווים ולכלול אות אחת ומספר אחד, נא לספק אות תקפה";
        }

        return message;
    }

    private void checkArgs(String data, ShuferalUserData userData, String message) {
        if (Objects.isNull(userData) || StringUtils.isBlank(data)) {
            log.warn(message);
            throw new IllegalArgumentException(message);
        }
    }
}