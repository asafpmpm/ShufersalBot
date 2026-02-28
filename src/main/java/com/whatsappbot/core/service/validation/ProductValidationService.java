package com.whatsappbot.core.service.validation;

import com.whatsappbot.domain.dto.ValidatedProductDto;

public interface ProductValidationService {
    ValidatedProductDto validateProducts(String userMessage);
}
