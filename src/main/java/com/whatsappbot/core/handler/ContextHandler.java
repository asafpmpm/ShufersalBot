package com.whatsappbot.core.handler;

import com.microsoft.playwright.BrowserContext;
import com.whatsappbot.config.configurer.AppConfigurer;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Log4j2
@Component
@RequiredArgsConstructor
public class ContextHandler {
    public String getBrowserContext(String userId, BrowserContext context) {
        log.info("Getting browser context for user: {}", userId);
        return context.storageState();
    }
}
