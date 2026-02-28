package com.whatsappbot.core.facade;

import com.whatsappbot.core.service.validation.ProductValidationService;
import com.whatsappbot.dao.UserDataDaoService;
import com.whatsappbot.domain.dto.ValidatedProductDto;
import com.whatsappbot.domain.entity.ShuferalUserData;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Log4j2
@Component
@RequiredArgsConstructor
public class ValidateProductFacade {

    private final ProductValidationService productValidationService;

    private final UserDataDaoService userDataDaoService;

    public ValidatedProductDto validateProducts(String userMessage, ShuferalUserData userData) {
        ValidatedProductDto validatedProductDto = productValidationService.validateProducts(userMessage);

        if (StringUtils.isNotBlank(validatedProductDto.getMessage())) {
            log.warn("Unable to process shop for user with ID: {}, cause - {}", userData.getId(), validatedProductDto.getMessage());
            return validatedProductDto;
        }
        return validatedProductDto;
    }
}
