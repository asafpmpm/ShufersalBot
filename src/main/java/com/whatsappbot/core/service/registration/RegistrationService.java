package com.whatsappbot.core.service.registration;

import com.microsoft.playwright.Page;
import com.whatsappbot.domain.entity.ShuferalUserData;

public interface RegistrationService {
    String registerUser(Page page, ShuferalUserData shuferalUserData);

    String confirmPhone(Page page, String number);
}
