package com.whatsappbot.core.handler;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Request;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Log4j2
@Component
@NoArgsConstructor
public class NavigateHandler {

    public void navigate(String url, Page page) {
        page.context().route("**/*", route -> {
            Request request = route.request();
            var resourceType = route.request().resourceType();
            resourceType = Objects.requireNonNullElse(resourceType, "");

            if (request.url().matches(".*\\.(png|jpg|jpeg|webp|gif|mp4|avi|mkv)$")
                    || request.url().startsWith("https://video")
                    || "image".equals(resourceType)
                    || resourceType.contains("media")
                    || resourceType.contains("video")
                    || resourceType.contains("mp4")
                    || resourceType.contains("gif")) {
                route.abort();
            } else {
                route.resume();
            }
        });

        try {
            page.navigate(url);
        } catch (Exception e) {
            log.info("Navigate failed");
        }
    }
}
