package com.whatsappbot.core.service.cart;

import com.whatsappbot.domain.dto.ExtractedRequestDataDto;

public interface AddProductService {
    Integer addProductToCart(ExtractedRequestDataDto extractedRequestDataDto, String productId, int quantity);
}
