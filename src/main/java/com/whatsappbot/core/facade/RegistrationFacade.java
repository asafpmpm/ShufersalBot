package com.whatsappbot.core.facade;

import com.whatsappbot.common.data.BrowserSession;
import com.whatsappbot.core.handler.ContextHandler;
import com.whatsappbot.core.service.holder.BrowserSessionHolder;
import com.whatsappbot.core.service.login.ShufersalLoginService;
import com.whatsappbot.core.service.registration.RegistrationService;
import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.dto.ProcessResultDto;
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
public class RegistrationFacade {

    private final ShufersalLoginService shufersalLoginService;

    private final ContextHandler contextHandler;

    private final RegistrationService registrationService;

    private final UserDataDaoService userDataDaoService;

    private final BrowserSessionHolder browserSessionHolder;

    public String login(final ShuferalUserData userData) {
        if (Objects.isNull(userData)) {
            log.warn("Unable to process login, user is not present");
            return "Unable to process login, user is not present";
        }

        String krogerPassword = userData.getPassword();
        String krogerEmailAddress = userData.getEmailAddress();

        if (StringUtils.isBlank(krogerEmailAddress) || StringUtils.isBlank(krogerPassword)) {
            log.warn("Credentials are absent");
            return "Credentials are absent";
        }

        for (int i = 0; i < 3; i++) {
            BrowserSession browserSession = new BrowserSession();
            browserSession.init(StringUtils.EMPTY);

            try {
                String login = shufersalLoginService.login(browserSession.getNewpage(), krogerEmailAddress, krogerPassword);
                log.info("Login process return message - {}", login);
                String browserContext = contextHandler.getBrowserContext(userData.getId(), browserSession.getBrowserContext());
                userData.setContext(browserContext);
                return login;
            }catch (Exception e){
                log.warn("Login process exception", e);
            }finally {
                browserSession.close();
            }
        }

        return "Login process exception for user with id " + userData.getId();
    }

}
