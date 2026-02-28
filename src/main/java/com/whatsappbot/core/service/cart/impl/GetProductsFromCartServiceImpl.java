package com.whatsappbot.core.service.cart.impl;

import com.whatsappbot.config.configurer.OkHttpConfigurer;
import com.whatsappbot.core.service.cart.GetProductsFromCartService;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import com.whatsappbot.domain.dto.ProcessedProductsDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.http.HttpHeaders;
import org.springframework.http.RequestEntity;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

@Log4j2
@Service
@RequiredArgsConstructor
final class GetProductsFromCartServiceImpl implements GetProductsFromCartService {

    private final OkHttpConfigurer okHttpConfigurer;

    @Override
    public ProcessedProductsDto getProductsFromCart(final ExtractedRequestDataDto extractedRequestDataDto) {
        Map<String, String> headers = new HashMap<>(extractedRequestDataDto.getHeaders());
        headers.put("accept", "*/*");
        headers.put("origin", "https://www.shufersal.co.il");
        headers.put("priority", "u=1, i");
        headers.put("content-type", "application/x-www-form-urlencoded; charset=UTF-8");
        headers.put("sec-fetch-dest", "empty");
        headers.put("sec-fetch-mode", "cors");
        headers.put("x-requested-with", "XMLHttpRequest");
        headers.remove("upgrade-insecure-requests");
        headers.remove("sec-fetch-user");

        HttpHeaders httpHeaders = new HttpHeaders();
        headers.forEach(httpHeaders::add);

        var req = RequestEntity.get("https://www.shufersal.co.il/online/he/cart/load?restoreCart=true")
                .headers(httpHeaders)
                .build();
        var restTemplate = okHttpConfigurer.createRestTemplateWithProxy();

        try  {
            var res = restTemplate.exchange(req, String.class);
            log.info("Received get cart products response, response status {}", res.getStatusCode());
            var body = res.getBody();

            if (body != null) {
                ProcessedProductsDto processedProductsDto = parseResponse(body);
                processedProductsDto.setCartLink("https://www.shufersal.co.il/online/he");
                return processedProductsDto;
            }
            return new ProcessedProductsDto();
        } catch (Exception e) {
            log.warn("Something went wrong while deleting products", e);
            return new ProcessedProductsDto();
        }
    }

    private String parseResponseType(Response response, ResponseBody body) throws IOException {
        String encoding = response.header("Content-Encoding");
        String responseBody;

        if ("gzip".equalsIgnoreCase(encoding)) {
            try (GZIPInputStream gzipInputStream = new GZIPInputStream(body.byteStream());
                 BufferedReader reader = new BufferedReader(new InputStreamReader(gzipInputStream))) {
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                responseBody = result.toString();
            }
        } else {
            responseBody = body.string();
        }
        return responseBody;
    }

    private ProcessedProductsDto parseResponse(String response) {
        if (StringUtils.isBlank(response)) {
            return new ProcessedProductsDto();
        }

        var processedProductsDto = new ProcessedProductsDto();

        Document doc = Jsoup.parse(response);
        Element currencyElement = doc.selectFirst("span.currencyBtnToggle");

        if (currencyElement != null) {
            currencyElement.select("small").remove();
            String price = currencyElement.text();
            processedProductsDto.setPrice(price);
        }

        Elements labels = doc.select("label.commentTitle");

        for (Element label : labels) {
            String labelText = label.text();
            processedProductsDto.getProductsDescriptions().add(labelText);
        }

        return processedProductsDto;
    }
}
