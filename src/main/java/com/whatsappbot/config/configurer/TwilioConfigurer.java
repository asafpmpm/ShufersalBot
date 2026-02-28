package com.whatsappbot.config.configurer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
@NoArgsConstructor
public class TwilioConfigurer {

    @Value("${twilio.creds.account-sid}")
    private String accountSID;

    @Value("${twilio.creds.auth-token}")
    private String authToken;

}
