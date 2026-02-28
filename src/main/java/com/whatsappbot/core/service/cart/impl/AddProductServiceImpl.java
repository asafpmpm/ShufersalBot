package com.whatsappbot.core.service.cart.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.whatsappbot.config.configurer.OkHttpConfigurer;
import com.whatsappbot.core.service.cart.AddProductService;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Log4j2
@Service
@RequiredArgsConstructor
final class AddProductServiceImpl implements AddProductService {

    private final OkHttpConfigurer okHttpConfigurer;

    @Override
    public Integer addProductToCart(ExtractedRequestDataDto extractedRequestDataDto, final String productId, int quantity) {
        OkHttpClient okHttpClient = okHttpConfigurer.getOkHttpClient();

        Request.Builder builder = new Request.Builder();
        Map<String, String> headers = extractedRequestDataDto.getHeaders();
        headers.put("accept", "*/*");
        headers.put("csrftoken", extractedRequestDataDto.getToken());
        headers.put("origin", "https://www.shufersal.co.il");
        headers.put("priority", "u=1, i");
        headers.put("sec-fetch-dest", "empty");
        headers.put("sec-fetch-mode", "cors");
        headers.put("x-requested-with", "XMLHttpRequest");
        headers.remove("upgrade-insecure-requests");

        headers.forEach(builder::addHeader);

        String generatedBody;
        try {
            generatedBody = createBody(quantity, productId);
        } catch (JsonProcessingException e) {
            log.warn("Unable to generate body count - {}, productId - {}, exception message - {}", quantity, productId, e.getMessage());
            return null;
        }

        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, generatedBody);

        Request request = builder.url("https://www.shufersal.co.il/online/he/cart/add?cartContext%5BopenFrom%5D=SEARCH" +
                        "&cartContext%5BrecommendationType%5D=REGULAR")
                .method("POST", body).build();

        try (Response response = okHttpClient.newCall(request).execute()) {
            log.info("Received add products response from kroger, response status {}", response.code());
            return response.code();
        } catch (IOException e) {
            log.warn("Something went wrong while adding products to kroger", e);
            return null;
        }
    }

    private String createBody(int count, String productId) throws JsonProcessingException {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("productCodePost", productId);
        requestBody.put("productCode", productId);
        requestBody.put("sellingMethod", "BY_UNIT");
        requestBody.put("qty", String.valueOf(count));
        requestBody.put("frontQuantity", String.valueOf(count));
        requestBody.put("comment", "");
        requestBody.put("affiliateCode", "");

        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.writeValueAsString(requestBody);
    }
}
