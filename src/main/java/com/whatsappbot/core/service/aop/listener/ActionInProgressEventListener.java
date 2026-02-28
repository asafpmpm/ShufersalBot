package com.whatsappbot.core.service.aop.listener;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.whatsappbot.api.TwilioUtils;
import com.whatsappbot.config.configurer.TwilioConfigurer;
import com.whatsappbot.core.service.aop.event.ActionInProgressEvent;
import com.whatsappbot.domain.dto.WebhookDataDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Log4j2
@Component
@RequiredArgsConstructor
public class ActionInProgressEventListener {

    private final TwilioUtils twilio;

    @EventListener
    public void onApplicationEvent(ActionInProgressEvent event) {
        WebhookDataDto webhookDataDto = event.getWebhookDataDto();

        var isValid = Objects.nonNull(webhookDataDto) && StringUtils.isNotBlank(webhookDataDto.getTo()) && StringUtils.isNotBlank(webhookDataDto.getFrom());

        if (!isValid) {
            return;
        }
        twilio.init();
        twilio.sendMessage(webhookDataDto.getFrom(), webhookDataDto.getTo(),event.getMessage());
    }
}
