package com.whatsappbot.common.data;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Proxy;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Getter
@Accessors(chain = true)
@NoArgsConstructor
public class BrowserSession {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext browserContext;
    private Page page;

    public void init(final String context) {
        this.playwright = Playwright.create();
        this.browser = playwright.firefox()
                .launch(new BrowserType.LaunchOptions().setHeadless(false)
                        .setProxy(new Proxy("http://45.93.225.22:12323")
                                .setUsername("14a9cf4aac77e")
                                .setPassword("b6a65f931f")
                        )
                );

        var opt = new Browser.NewContextOptions()
                .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .setIgnoreHTTPSErrors(true);

        if (StringUtils.isNotBlank(context)) {
            opt.setStorageState(context);
        }

        this.browserContext = browser.newContext(opt);
        this.page = browserContext.newPage();
    }

    public Page getNewpage() {
        try {
            page.close();
            return browserContext.newPage();
        } catch (Exception e) {
            return this.page;
        }
    }

    public void close() {
        if (Objects.nonNull(page) && !page.isClosed()) {
            try {
                LocalDateTime now = LocalDateTime.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH-mm-ss");
                String formattedDateTime = now.format(formatter);
                page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("/pic/" + formattedDateTime + ".png")));
                page.close();
            } catch (Exception ignore) {
            }
        }
        if (Objects.nonNull(browserContext)) {
            try {
                browserContext.close();
            } catch (Exception ignore) {
            }
        }
        if (Objects.nonNull(browser)) {
            try {
                browser.close();
            } catch (Exception ignore) {
            }
        }
        if (Objects.nonNull(playwright)) {
            try {
                playwright.close();
            } catch (Exception ignore) {
            }
        }
    }
}
