package com.whatsappbot.core.service.cart.impl;

import com.whatsappbot.config.configurer.OkHttpConfigurer;
import com.whatsappbot.core.service.cart.ClearCartService;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import okhttp3.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.RequestEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Log4j2
@Service
@RequiredArgsConstructor
final class ClearCartServiceImpl implements ClearCartService {

    private final OkHttpConfigurer okHttpConfigurer;

    @Override
    public Integer clearCart(final ExtractedRequestDataDto extractedRequestDataDto) {
        var restTemplate = okHttpConfigurer.createRestTemplateWithProxy();

        HttpHeaders httpHeaders = new HttpHeaders();
        extractedRequestDataDto.getHeaders().forEach(httpHeaders::add);


        httpHeaders.set("accept", "*/*");
        httpHeaders.set("origin", "https://www.shufersal.co.il");
        httpHeaders.set("priority", "u=1, i");
        httpHeaders.set("content-type", "application/x-www-form-urlencoded; charset=UTF-8");
        httpHeaders.set("sec-fetch-dest", "empty");
        httpHeaders.set("sec-fetch-mode", "cors");
        httpHeaders.set("x-requested-with", "XMLHttpRequest");
        httpHeaders.remove("upgrade-insecure-requests");


        String generatedBody = "&CSRFToken=" + extractedRequestDataDto.getToken();

//        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded; charset=UTF-8");
//        RequestBody body = RequestBody.create(mediaType, generatedBody);

        var request = RequestEntity.post("https://www.shufersal.co.il/online/he/cart/remove")
                .headers(httpHeaders)
                .body(generatedBody);




        try  {
            var response = restTemplate.exchange(request, String.class);
            log.info("Received delete products response, response status {}", response.getStatusCode());
            return response.getStatusCode().value();
        } catch (Exception e) {
            log.warn("Something went wrong while deleting products", e);
            return null;
        }
    }
}
