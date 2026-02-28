package com.whatsappbot.config.configurer;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@NoArgsConstructor
@Getter
public class AppConfigurer {

    @Value("${app.write-context}")
    private boolean writeContext;

    @Value("${app.context-path}")
    private String contextPath;
}

