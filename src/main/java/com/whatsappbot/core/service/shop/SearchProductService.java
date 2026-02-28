package com.whatsappbot.core.service.shop;

import com.whatsappbot.domain.dto.ExtractedRequestDataDto;

import java.io.IOException;

public interface SearchProductService {
    String getProductId(String productName, ExtractedRequestDataDto extractedRequestDataDto) throws IOException;
}
