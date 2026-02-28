package com.whatsappbot.core.facade;

import com.whatsappbot.common.data.BrowserSession;
import com.whatsappbot.core.service.login.ShufersalLoginService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@RequiredArgsConstructor
public class ShuferalLoginFacade {

    private final ShufersalLoginService shufersalLoginService;

    public String login(final BrowserSession browserSession, final String email, final String password) {
        boolean loginRequired = shufersalLoginService.isLoginRequired(browserSession.getPage());

        if (loginRequired) {
            return shufersalLoginService.login(browserSession.getNewpage(), email, password);
        }

        return StringUtils.EMPTY;
    }
}
