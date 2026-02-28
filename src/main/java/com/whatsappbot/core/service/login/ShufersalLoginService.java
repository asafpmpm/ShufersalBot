package com.whatsappbot.core.service.login;

import com.microsoft.playwright.Page;

public interface ShufersalLoginService {
    String login(Page page, String email, String password);

    boolean isLoginRequired(Page page);
}
