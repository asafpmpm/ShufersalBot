package com.whatsappbot.core.service.registration.impl;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.LoadState;
import com.whatsappbot.core.handler.NavigateHandler;
import com.whatsappbot.core.service.registration.RegistrationService;
import com.whatsappbot.domain.entity.ShuferalUserData;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
final class RegistrationServiceImpl implements RegistrationService {

    private final NavigateHandler navigateHandler;

    @Override
    public String registerUser(Page page, ShuferalUserData shuferalUserData) {
        try {
            navigateHandler.navigate("https://www.shufersal.co.il/online/he/register", page);
            page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        } catch (PlaywrightException e) {
            log.warn("Page reload applied");
            navigateHandler.navigate("https://www.shufersal.co.il/online/he/register", page);
            page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        }

//        page.locator("input#register_lastName").fill(shuferalUserData.getLastName());
//        page.locator("input#register_firstName").fill(shuferalUserData.getFirstName());
//        page.locator("input#register_phone").fill(shuferalUserData.getNumber());
//        page.locator("input#register_idNumber").fill(shuferalUserData.getCartId());
//
//        List<String> dates = Arrays.stream(shuferalUserData.getDate().split("/")).toList();

//        dates.forEach(date-> {
//            page.locator("input#j_birthday").type(date);
//            page.waitForTimeout(500);
//        });

        page.locator("input#register_email").fill(shuferalUserData.getEmailAddress());
        page.locator("input#password").fill(shuferalUserData.getPassword());
        page.locator("input[id='register.checkPwd']").fill(shuferalUserData.getPassword());

        page.locator("button.btn.btn-save").click();
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        if (page.locator("input[name='n1']").count()> 0) {
            return StringUtils.EMPTY;
        }

        return "Something went wrong, please check your provided data";
    }

    @Override
    public String confirmPhone(Page page, String number) {
        page.locator("input[name='n1']").last().fill( String.valueOf(number.charAt(0)));
        page.locator("input[name='n2']").last().fill( String.valueOf(number.charAt(1)));
        page.locator("input[name='n3']").last().fill( String.valueOf(number.charAt(2)));
        page.locator("input[name='n4']").last().fill( String.valueOf(number.charAt(3)));
        page.locator("input[name='n5']").last().fill( String.valueOf(number.charAt(4)));
        page.locator("input[name='n6']").last().fill( String.valueOf(number.charAt(5)));

        page.click("button.btn-small.btn-gray.js-otp-submit");

        page.waitForLoadState(LoadState.DOMCONTENTLOADED);

        if (page.locator("input[name='n1']").count() > 0) {
            return "Number is incorrect";
        }

        Document document = Jsoup.parse(page.content());
        Elements elements = document.select("input#js-site-search-input.textHolder.js-typeahead-suggestions.tt-input");

        if(!elements.isEmpty()) {
            log.info("Registered successfully");
            return StringUtils.EMPTY;
        }

        log.warn("Unable to find suggestions");
        return "Something went wrong, unable to login";
    }
}
