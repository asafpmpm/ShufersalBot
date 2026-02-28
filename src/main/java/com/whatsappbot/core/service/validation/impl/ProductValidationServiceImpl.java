package com.whatsappbot.core.service.validation.impl;

import com.whatsappbot.core.service.validation.ProductValidationService;
import com.whatsappbot.domain.dto.ProductDto;
import com.whatsappbot.domain.dto.ValidatedProductDto;
import com.whatsappbot.domain.utils.TryUtils;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Log4j2
@Service
@NoArgsConstructor
public final class ProductValidationServiceImpl implements ProductValidationService {

    @Override
    public ValidatedProductDto validateProducts(String userMessage) {
        var validatedProductDto = new ValidatedProductDto();

        if (StringUtils.isBlank(userMessage)) {
            validatedProductDto.setMessage("לא ניתן לאמת את המוצר כי ההודעה ריקה");
            return validatedProductDto;
        }

        Set<ProductDto> productDtos = Arrays.stream(userMessage.split("\n"))
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .map(this::validateProduct)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        validatedProductDto.setProducts(productDtos);

        if (productDtos.isEmpty()) {
            validatedProductDto.setMessage("סופקו ערכים בפורמט שגוי.\nאנא הזן ערכים תקינים");
            return validatedProductDto;
        }

        productDtos.stream()
                .filter(productDto -> productDto.getProductCount() <= 0)
                .findFirst()
                .ifPresent(productDto -> validatedProductDto
                        .setMessage("""
                                ערכים בפורמט שגוי סופקו עבור המוצר %s.
                                נא להזין ערכים חוקיים. הכמות חייבת להיות 1 או יותר.
                                דוּגמָה:
                                אפל 2
                                מיץ 1
                                """
                                .formatted(productDto.getProductName())));

        return validatedProductDto;
    }

    private ProductDto validateProduct(String s) {
        String[] split = s.split(" ");

        if (split.length < 2) {
            return new ProductDto()
                    .setProductCount(0)
                    .setProductName(s);
        }

        var countString = split[split.length - 1];

        var result = TryUtils.tryGet(() -> Integer.parseInt(countString))
                .onFail(e -> log.warn("Unable to parse product number: {}", countString));

        if (result.isFailure()) {
            return new ProductDto()
                    .setProductCount(0)
                    .setProductName(s);
        }
        var count = result.orElseThrow();


        return new ProductDto()
                .setProductCount(count)
                .setProductName(s.substring(0, s.length() - countString.length()).trim());
    }
}
