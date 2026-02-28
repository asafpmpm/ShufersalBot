package com.whatsappbot.core.service.aop.event;

import com.whatsappbot.domain.dto.WebhookDataDto;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class ActionInProgressEvent extends ApplicationEvent {

    private final WebhookDataDto webhookDataDto;

    private final String message;

    public ActionInProgressEvent(Object source, WebhookDataDto webhookDataDto, String message) {
        super(source);
        this.webhookDataDto = webhookDataDto;
        this.message = message;
    }
}
