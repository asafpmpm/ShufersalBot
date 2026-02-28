package com.whatsappbot.api;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.whatsappbot.config.configurer.TwilioConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class TwilioUtils {
    public static final String MENU_SID = "HXcda6964610ccc8e99207e46d4ccef126";
    private static final boolean IS_DEV = false;

    private final TwilioConfigurer twilioConfigurer;

    public void init() {
        Twilio.init(twilioConfigurer.getAccountSID(), twilioConfigurer.getAuthToken());
    }


    public void sendMessage(String from, String to, String message) {
        if (!StringUtils.hasText(message)) {
            throw new IllegalArgumentException("Message cannot be sent with empty content");
        }
        if (IS_DEV) {
            log.info("Sending message from {} to {} with message {}", from, to, message);
            return;
        }
        Message.creator(
                        new com.twilio.type.PhoneNumber(from),
                        new com.twilio.type.PhoneNumber(to),
                        message)
                .create();
    }

    public void sendMenu(String from, String to) {
        if (IS_DEV) {
            log.info("Sending menu from {} to {}", from, to);
            return;
        }
        Message.creator(
                        new com.twilio.type.PhoneNumber(from),
                        new com.twilio.type.PhoneNumber(to),
                        "")
                .setContentSid(MENU_SID)
                .create();
    }
}
