package com.whatsappbot.core.service.cart;

import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import com.whatsappbot.domain.dto.ProcessedProductsDto;

public interface GetProductsFromCartService {
    ProcessedProductsDto getProductsFromCart(ExtractedRequestDataDto extractedRequestDataDto);
}
