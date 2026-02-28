package com.whatsappbot.core.facade;

import com.whatsappbot.core.service.cart.AddProductService;
import com.whatsappbot.core.service.shop.SearchProductService;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import com.whatsappbot.domain.dto.ProductDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Log4j2
@Component
@RequiredArgsConstructor
public class ProcessProductsFacade {

    private final SearchProductService searchProductService;

    private final AddProductService addProductService;

    public List<String> searchAndAddProduct(final Collection<ProductDto> productDtos, final ExtractedRequestDataDto extractedRequestDataDto) {
        if (Objects.isNull(productDtos)) {
            throw new IllegalArgumentException("Products list is null");
        }

        List<String> missingProducts = new ArrayList<>();

        productDtos.forEach(productDto -> {
            String productId = StringUtils.EMPTY;

            try {
                productId = searchProductService.getProductId(productDto.getProductName(), extractedRequestDataDto);
            } catch (IOException e) {
                log.warn("Could not get product id from search product - {}", productDto.getProductName());
                missingProducts.add(productDto.getProductName());
                return;
            }
            if (StringUtils.isBlank(productId)) {
                log.warn("Product - {} is missed", productDto.getProductName());
                missingProducts.add(productDto.getProductName());
                return;
            }
            for (int i = 0; i < 3; i++) {
                Integer addProductToCartCode = addProductService.addProductToCart(extractedRequestDataDto, productId, productDto.getProductCount());

                if (Objects.isNull(addProductToCartCode)) {
                    log.warn("Product - {} is missed", productDto.getProductName());
                    continue;
                }
                var unValid = addProductToCartCode != 200 && addProductToCartCode != 206;
                if (unValid) {
                    log.warn("Product - {} is missed", productDto.getProductName());
                    continue;
                }
                return;
            }

            missingProducts.add(productDto.getProductName());
        });

        log.info("Missing products size: {}", missingProducts.size());
        return missingProducts;
    }
}
