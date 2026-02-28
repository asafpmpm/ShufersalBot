package com.whatsappbot.core.facade;

import com.whatsappbot.common.data.BrowserSession;
import com.whatsappbot.core.handler.ContextHandler;
import com.whatsappbot.core.service.cart.ClearCartService;
import com.whatsappbot.core.service.cart.GetProductsFromCartService;
import com.whatsappbot.core.service.extractor.ExtractTokenService;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import com.whatsappbot.domain.dto.ProcessedProductsDto;
import com.whatsappbot.domain.dto.ProductDto;
import com.whatsappbot.domain.entity.ShuferalUserData;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Log4j2
@Component
@RequiredArgsConstructor
public class ProcessShopFacade {

    private final ContextHandler contextHandler;

    private final ShuferalLoginFacade shuferalLoginFacade;

    private final ExtractTokenService extractTokenService;

    private final ClearCartService clearCartService;

    private final ProcessProductsFacade processProductsFacade;

    private final GetProductsFromCartService getProductsFromCartService;

    public ProcessedProductsDto processKrogerShop(final ShuferalUserData userData, Collection<ProductDto> productDtoList) {
        var processedProductsDto = new ProcessedProductsDto();

        if (Objects.isNull(userData)) {
            processedProductsDto.setMessage("Something went wrong, user is not found");
            return new ProcessedProductsDto();
        }

        String password = userData.getPassword();
        String emailAddress = userData.getEmailAddress();

        if (StringUtils.isBlank(password) || StringUtils.isBlank(emailAddress)) {
            processedProductsDto.setMessage("User credentials is absent, please add your account firstly");
            log.warn("User credentials is absent, user ID: {}", userData.getId());
            return processedProductsDto;
        }

        var loginBrowserSession = new BrowserSession();
        loginBrowserSession.init(userData.getContext());

        try {
            String login = shuferalLoginFacade.login(loginBrowserSession, emailAddress, password);

            if (StringUtils.isNotBlank(login)) {
                processedProductsDto.setMessage(login);
                loginBrowserSession.close();
                return processedProductsDto;
            }
        } catch (Exception exception) {
            log.info("Kroger login failed for user with ID: {}, retry applied", userData.getId());
            try {
                shuferalLoginFacade.login(loginBrowserSession, emailAddress, password);
            } catch (Exception krogerLoginException) {
                log.warn("Kroger retry failed for user with ID: {}", userData.getId());

                processedProductsDto.setMessage("הכניסה נכשלה לאחר ניסיון חוזר, אנא נסה מאוחר יותר");
                loginBrowserSession.close();
                return processedProductsDto;
            }
        }

        String browserContext = contextHandler.getBrowserContext(userData.getId(), loginBrowserSession.getBrowserContext());
        loginBrowserSession.close();
        var browserSession = new BrowserSession();
        browserSession.init(browserContext);

        try {
            ExtractedRequestDataDto extractedRequestDataDto = extractTokenService.extractToken(browserSession);
            log.info("Clearing cart process started for user with ID: {}", userData.getId());

            clearCartService.clearCart(extractedRequestDataDto);
            log.info("Finding products for user with ID: {}", userData.getId());

            List<String> missing = processProductsFacade.searchAndAddProduct(productDtoList, extractedRequestDataDto);
            log.info("Getting products for user with ID: {}", userData.getId());

            ProcessedProductsDto productsFromCart = getProductsFromCartService.getProductsFromCart(extractedRequestDataDto);

            productsFromCart.getMissedProducts().addAll(missing);
            log.info("Return products list for user with ID: {}", userData.getId());
            return productsFromCart;
        } catch (Exception e) {
            log.warn("Exception occurred while clearing kroger cart", e);
            processedProductsDto.setMessage("משהו השתבש, אנא נסה מאוחר יותר");
            return processedProductsDto;
        } finally {
            if (Objects.nonNull(browserSession.getBrowserContext())) {
                String finalBrowserContext = contextHandler.getBrowserContext(userData.getId(), browserSession.getBrowserContext());
                userData.setContext(finalBrowserContext);
                browserSession.close();
            }
            log.info("Kroger browser session closed for user with ID: {}", userData.getId());
        }
    }
}
