package com.whatsappbot.api;

import com.whatsappbot.bot.CommandProcessor;
import com.whatsappbot.bot.StatusProcessor;
import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.dto.WebhookDataDto;
import com.whatsappbot.domain.entity.ShuferalUserData;
import com.whatsappbot.domain.enums.ProcessStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@Log4j2
@RequestMapping("bot-test")
@RestController
@RequiredArgsConstructor
public class ShufersalController {

    private final UserDataDaoService userDataDaoService;

    private final CommandProcessor commandProcessor;

    private final StatusProcessor statusProcessor;

    private final TwilioUtils twilioUtils;

    public void testReceiveMessage(String from, String to, String body){
        receiveMessage(from, to, body, "MessageSid", "SmsStatus", "NumMedia", "MediaContentType", "MediaSid", "AccountSid", "ApiVersion");
    }


    @PostMapping("/test")
    public void receiveMessage(@RequestParam("From") String from,
                               @RequestParam("To") String to,
                               @RequestParam("Body") String body,
                               @RequestParam("MessageSid") String messageSid,
                               @RequestParam("SmsStatus") String smsStatus,
                               @RequestParam(value = "NumMedia", required = false) String numMedia,
                               @RequestParam(value = "MediaContentType", required = false) String mediaContentType,
                               @RequestParam(value = "MediaSid", required = false) String mediaSid,
                               @RequestParam("AccountSid") String accountSid,
                               @RequestParam("ApiVersion") String apiVersion) {
        twilioUtils.init();
        String userId = StringUtils.substringAfter(from, ":");
        ShuferalUserData userData = userDataDaoService.findById(userId);

        if (Objects.isNull(userData)) {
            userData = new ShuferalUserData();
            log.info("New user with number - {} started a bot", userId);
            userData.setId(userId);
            userData.setProcessStatus(ProcessStatus.NONE);
            userDataDaoService.save(userData);
            twilioUtils.sendMessage(from, to, "ברוכים הבאים ל-Whatsapp To Shop, לשם אנו שולחים את רשימת המצרכים שלך ישירות מצ'אט הווטסאפ שלך לעגלת shufersal.co.il");
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignore) {

            }
            twilioUtils.sendMenu(from, to);
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignore) {

            }
            twilioUtils.sendMessage(from, to, "אם ברצונך לבטל תהליך, נא לכתוב CANCEL בכל מקרה. \nאם התהליך הסתיים, הזן כל תו כדי לקבל תפריט");
            return;
        }

        if (body.equalsIgnoreCase("cancel")) {
            userData.setProcessStatus(ProcessStatus.NONE);
            userDataDaoService.save(userData);
            twilioUtils.sendMenu(from, to);
            twilioUtils.sendMessage(from, to, "אם ברצונך לבטל תהליך, נא לכתוב CANCEL בכל מקרה. \nאם התהליך הסתיים, הזן כל תו כדי לקבל תפריט");

            return;
        }

        String message = commandProcessor.processCommand(body, userId);

        if (StringUtils.isBlank(message)) {
            WebhookDataDto webhookDataDto = new WebhookDataDto();
            webhookDataDto.setTo(to);
            webhookDataDto.setFrom(from);
            message = statusProcessor.processStatus(userId, body, webhookDataDto);
        }

        if (StringUtils.isNotBlank(message)) {
            twilioUtils.sendMessage(from, to, message);
            return;
        }

        twilioUtils.sendMessage(from, to, "אם ברצונך לבטל תהליך, נא לכתוב CANCEL בכל מקרה. \nאם התהליך הסתיים, הזן כל תו כדי לקבל תפריט");
        twilioUtils.sendMenu(from, to);


    }
}
