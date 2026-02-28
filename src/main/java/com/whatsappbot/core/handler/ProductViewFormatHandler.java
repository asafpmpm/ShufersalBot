package com.whatsappbot.core.handler;

import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Objects;

@Log4j2
@Component
@NoArgsConstructor
public class ProductViewFormatHandler {

    public String formatProductsView(Collection<String> products) {
        StringBuilder result = new StringBuilder();
        int count = 1;

        if (Objects.isNull(products) || products.isEmpty()) {
            log.warn("Unable to format product view, nothing to format");
            return result.toString();
        }

        return getFormatProducts(products, result, count);
    }

    public String formatMissedProductsView(Collection<String> products) {
        StringBuilder result = new StringBuilder();
        int count = 1;

        if (Objects.isNull(products) || products.isEmpty()) {
            log.warn("Unable to format missed product view, nothing to format");
            return result.toString();
        }

        result.append("מוצרים שלא נמצאו:").append("\n");

        return getFormatProducts(products, result, count);
    }

    private @NotNull String getFormatProducts(Collection<String> products, StringBuilder result, int count) {
        for (String product : products) {
            result.append(count).append(".").append(StringUtils.SPACE).append(product).append("\n");
            count++;
        }
        return result.toString();
    }
}
