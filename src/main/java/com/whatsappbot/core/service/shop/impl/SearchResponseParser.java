package com.whatsappbot.core.service.shop.impl;

import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@NoArgsConstructor
final class SearchResponseParser {

    public String parseProductId(String response,String productName) {
        if (StringUtils.isBlank(response)) {
            log.warn("Response is empty, unable to parse productId");
        }

        Document doc = Jsoup.parse(response);
        Elements products = doc.select("li.SEARCH.tileBlock.miglog-prod");

        for (Element product : products) {
            String productCode = product.attr("data-product-code");
            if (!productCode.isEmpty()) {
                log.info("Found product with code {}", productCode);
                return productCode;
            }
        }

        products = doc.select("li[class=\"miglog-prod miglog-sellingmethod-by_unit\"]");

        for (Element product : products) {
            var productNameHtml = product.attr("data-product-name");
            if (!productNameHtml.contains(productName)){
                continue;
            }
            String productCode = product.attr("data-product-code");
            if (productCode.isBlank()) {
                continue;
            }
            log.info("Found product with code {}", productCode);
            return productCode;
        }


        return StringUtils.EMPTY;
    }
}
