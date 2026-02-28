package com.whatsappbot.core.processor;

import com.whatsappbot.core.facade.ProcessShopFacade;
import com.whatsappbot.core.handler.ProductViewFormatHandler;
import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.dto.ProcessedProductsDto;
import com.whatsappbot.domain.dto.ValidatedProductDto;
import com.whatsappbot.domain.entity.ShuferalUserData;
import com.whatsappbot.domain.enums.ProcessStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Log4j2
@Component
@RequiredArgsConstructor
public class ShopProcessor {

    private final UserDataDaoService userDataDaoService;

    private final ProcessShopFacade processShopFacade;

    private final ProductViewFormatHandler productViewFormatHandler;

    public String processShop(final String userId, ValidatedProductDto validatedProductDto) {
        ShuferalUserData userData = userDataDaoService.findById(userId);
        String message = StringUtils.EMPTY;

        if (Objects.isNull(userData)) {
            log.warn("Unable to find user by passed user ID: {}", userId);
            return "Unable to find user by userId: " + userId;
        }

        ProcessedProductsDto processedProductsDto = processShopFacade.processKrogerShop(userData, validatedProductDto.getProducts());

        if (processedProductsDto != null) {
            String processedProductsDtoMessage = processedProductsDto.getMessage();

            if (StringUtils.isNotBlank(processedProductsDtoMessage)) {
                log.warn("Unable to process shop for user with ID: {}, cause - {}", userData.getId(), processedProductsDtoMessage);
                message = processedProductsDtoMessage;
            } else {
                log.info("Shop has been processed for user with ID: {}", userData.getId());

                List<String> productsDescriptions = processedProductsDto.getProductsDescriptions();
                List<String> missedProducts = processedProductsDto.getMissedProducts();

                String formattedProductsView = productViewFormatHandler.formatProductsView(productsDescriptions);
                String missedProductsView = productViewFormatHandler.formatMissedProductsView(missedProducts);

                message = formattedProductsView +
                        "\n" + "סה\"כ מחיר - " + "₪" + Objects.requireNonNullElse(processedProductsDto.getPrice(),"0") + "\n"
                        + missedProductsView
                        + "\nהקניות שלך מוכנות! פשוט לחץ על הקישור, בדוק את המוצרים שלך וסיים את התשלום: " + processedProductsDto.getCartLink()
                        + "\n שים לב שמוצרים שאינם זמינים עשויים להיות זמינים במיקום אחר.";
            }
        }

        userData.setProcessStatus(ProcessStatus.NONE);
        userDataDaoService.save(userData);
        return message;
    }
}
