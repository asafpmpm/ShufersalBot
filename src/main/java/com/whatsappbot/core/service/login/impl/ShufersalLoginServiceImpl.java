package com.whatsappbot.core.service.login.impl;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.LoadState;
import com.whatsappbot.core.handler.NavigateHandler;
import com.whatsappbot.core.service.capture.CaptureRequestService;
import com.whatsappbot.core.service.login.ShufersalLoginService;
import com.whatsappbot.domain.dto.CapturedRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Log4j2
@Service
@RequiredArgsConstructor
public class ShufersalLoginServiceImpl implements ShufersalLoginService {

    private final NavigateHandler navigateHandler;

    private final CaptureRequestService captureRequestService;

    @Override
    public String login(Page page, final String email, final String password) {
        String result;
        try {
            navigateHandler.navigate("https://www.shufersal.co.il/online/he/login", page);
            page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        } catch (PlaywrightException e) {
            log.warn("Cart page reload applied");
            navigateHandler.navigate("https://www.shufersal.co.il/online/he/login", page);
            page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        }

        fillData(email, "#j_username", page);
        result = fillData(password, "#j_password", page);

        if (StringUtils.isNotBlank(result)) {
            log.warn("Elements are absent, unable to login to Shuferal with email - {}", email);
            return result;
        }

        if (page.locator("form#loginForm button[type=submit].btn-login").count() > 0) {
            page.locator("form#loginForm button[type=submit].btn-login").first().click();
        } else if (page.locator("button.btn-login.btn-big").count() > 0) {
            page.locator("button.btn-login.btn-big").first().click();
        } else {
            log.warn("Unable to find log in button for email - {}", email);
        }

        try {
            page.waitForLoadState(LoadState.NETWORKIDLE);
        } catch (PlaywrightException e) {
            log.warn("Network idle wait failed after login submit");
        }
        page.waitForTimeout(2000);

        if (!page.url().contains("/login")) {
            log.info("Login processed successfully for {}", email);
            return StringUtils.EMPTY;
        }

        Document document = Jsoup.parse(page.content());
        String errorText = extractLoginError(document);
        if (StringUtils.isNotBlank(errorText)) {
            if (errorText.contains("שם משתמש או סיסמה לא נכונים")) {
                log.warn("Invalid email address - {} or password", email);
                return "שם משתמש או סיסמה לא נכונים";
            }
            return errorText;
        }

        Elements elements = document.select("div.title-notAnonymous");

        if (!elements.isEmpty()) {
            log.info("Login processed successfully for {}", email);
            return StringUtils.EMPTY;
        }

        log.warn("Unable to find suggestions for {}", email);
        return "משהו השתבש, לא ניתן להתחבר";
    }

    @Override
    public boolean isLoginRequired(Page page) {
        CapturedRequestDto capturedRequestDto = captureRequestService
                .captureKrogerRequest(page, "https://www.shufersal.co.il/online/he/A", "https://www.shufersal.co.il/online/he/A");

        byte[] body = capturedRequestDto.getBody();
        String response = new String(body, StandardCharsets.UTF_8);

        return isAuthRequired(response);
    }

    private String fillData(String data, String selector, Page page) {
        try {
            page.waitForSelector(selector, new Page.WaitForSelectorOptions().setTimeout(10000));
        } catch (PlaywrightException e) {
            log.warn("Login field not found in time: {}", selector);
        }

        if (page.locator(selector).count() > 0) {
            page.locator(selector).first().fill(data);
            log.info("Login data filled");
            return StringUtils.EMPTY;
        } else {
            return "Unable to login";
        }
    }

    private String extractLoginError(Document document) {
        String[] selectors = new String[]{
                "p[role=alert]",
                "div.error-message",
                "div.server-error-message",
                "div.loyalty-eroor-message",
                "span.field-validation-error",
                "span#j_username-error",
                "span#j_password-error"
        };

        for (String selector : selectors) {
            Element element = document.selectFirst(selector);
            if (element != null && StringUtils.isNotBlank(element.text())) {
                return element.text().trim();
            }
        }

        return StringUtils.EMPTY;
    }

    private boolean isAuthRequired(String html) {
        if (StringUtils.isBlank(html)) {
            return true;
        }

        Document document = Jsoup.parse(html);
        Elements elements = document.select("div.title-notAnonymous");
        return elements.isEmpty();
    }
}
