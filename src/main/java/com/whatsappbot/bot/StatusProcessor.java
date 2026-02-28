package com.whatsappbot.bot;

import com.whatsappbot.core.facade.GoogleSheetFacade;
import com.whatsappbot.core.facade.RegistrationFacade;
import com.whatsappbot.core.facade.ValidateProductFacade;
import com.whatsappbot.core.processor.ShopProcessor;
import com.whatsappbot.core.service.aop.event.ActionInProgressEvent;
import com.whatsappbot.core.service.holder.BrowserSessionHolder;
import com.whatsappbot.core.service.registration.handler.RegistrationActionHandler;
import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.dto.ValidatedProductDto;
import com.whatsappbot.domain.dto.WebhookDataDto;
import com.whatsappbot.domain.entity.ShuferalUserData;
import com.whatsappbot.domain.enums.ProcessStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Log4j2
@Component
@RequiredArgsConstructor
public class StatusProcessor {

    private final UserDataDaoService userDataDaoService;

    private final ValidateProductFacade validateProductFacade;

    private final ApplicationEventPublisher applicationEventPublisher;

    private final GoogleSheetFacade googleSheetFacade;

    private final ShopProcessor shopProcessor;

    private final RegistrationActionHandler registrationActionHandler;

    private final RegistrationFacade registrationFacade;

    private final BrowserSessionHolder browserSessionHolder;

    public String processStatus(final String userId, final String userMessage, final WebhookDataDto webhookDataDto) {
        ShuferalUserData userData = userDataDaoService.findById(userId);
        String message = StringUtils.EMPTY;

        if (Objects.isNull(userData)) {
            userData = new ShuferalUserData();
            log.info("New user with number - {} started a bot", userId);
            userData.setId(userId);
            userData.setProcessStatus(ProcessStatus.NONE);
            return message;
        }

        switch (userData.getProcessStatus()) {
            case S_PENDING_EMAIL:
                log.info("User with ID: {} called email action", userId);
                message = registrationActionHandler.processEmail(userMessage, userData);
                break;
            case S_PENDING_PASSWORD:
                log.info("User with ID: {} called password action", userId);
                message = registrationActionHandler.processPassword(userMessage, userData);

                if (StringUtils.isNotBlank(message)) {
                    break;
                }
                applicationEventPublisher.publishEvent(new ActionInProgressEvent(this, webhookDataDto,
                        "תודה שסיפקת את האישורים שלך. אנא המתן מספר דקות."));
                String login = registrationFacade.login(userData);

                if (login.equalsIgnoreCase("שם משתמש או סיסמה לא נכונים")) {
                    userData.setProcessStatus(ProcessStatus.S_PENDING_EMAIL);
                    userDataDaoService.save(userData);
                    message = login + "אנא ספק כתובת דוא ל וסיסמה חוקיים או הקלד ביטול כדי לחזור לתפריט הראשי\n";
                    break;
                } else if (StringUtils.isBlank(login)) {
                    message = "התחברת בהצלחה.\nאנא שלח כל סמל כדי להמשיך";
                    userData.setProcessStatus(ProcessStatus.NONE);
                    userDataDaoService.save(userData);
                    break;
                } else {
                    message = login;
                    userData.setProcessStatus(ProcessStatus.NONE);
                    userDataDaoService.save(userData);
                    break;
                }
            case S_SHOP:
                ValidatedProductDto validatedProductDto = validateProductFacade.validateProducts(userMessage, userData);

                if (StringUtils.isNotBlank(validatedProductDto.getMessage())) {
                    message = validatedProductDto.getMessage();
                    break;
                }
                userData.setProcessStatus(ProcessStatus.IN_PROGRESS);
                userDataDaoService.save(userData);

                applicationEventPublisher.publishEvent(new ActionInProgressEvent(this, webhookDataDto,
                        "מְרַגֵשׁ! הרשימה שלך נשלחה לכתובת shufersal.co.il, בקרוב נשיב לך עם קישור לעגלה\n"));
                message = shopProcessor.processShop(userData.getId(), validatedProductDto) + "\n אנא שלח כל סמל כדי להמשיך";
                break;
            case IN_PROGRESS:
                message = "אנא המתן עד לסיום";
                break;
            case FEEDBACK:
                message = """
                        תודה על המשוב שלך!

                        אנא הזן סמל כלשהו כדי להמשיך
                                                          \s""";
                googleSheetFacade.processFeedBack(userData, userMessage);
                userData.setProcessStatus(ProcessStatus.NONE);
                userDataDaoService.save(userData);
                break;
            default:
                message = "";
                log.info("Unknown status for user with ID - {}", userId);
                break;
        }

        return message;
    }
}
