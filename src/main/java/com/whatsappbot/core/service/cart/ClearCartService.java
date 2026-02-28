package com.whatsappbot.core.service.cart;

import com.whatsappbot.domain.dto.ExtractedRequestDataDto;

public interface ClearCartService {
    Integer clearCart(ExtractedRequestDataDto extractedRequestDataDto);
}
