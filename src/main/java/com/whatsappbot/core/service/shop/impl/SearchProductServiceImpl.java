package com.whatsappbot.core.service.shop.impl;

import com.whatsappbot.config.configurer.OkHttpConfigurer;
import com.whatsappbot.core.service.shop.SearchProductService;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.RequestEntity;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Objects;
import java.util.zip.GZIPInputStream;

@Log4j2
@Service
@RequiredArgsConstructor
final class SearchProductServiceImpl implements SearchProductService {

    private final OkHttpConfigurer okHttpConfigurer;

    private final SearchResponseParser searchResponseParser;


    @Override
    public String getProductId(final String productName, ExtractedRequestDataDto extractedRequestDataDto) throws IOException {
        return getProductIdWithRestTemplate(productName, extractedRequestDataDto);
    }

    private String getProductIdWithRestTemplate(final String productName, ExtractedRequestDataDto extractedRequestDataDto) {
        var restTemplate = okHttpConfigurer.createRestTemplateWithProxy();
        HttpHeaders headers = new HttpHeaders();
        extractedRequestDataDto.getHeaders().forEach(headers::add);

        var req = RequestEntity.get("https://www.shufersal.co.il/online/he/search?text=" + productName)
                .headers(headers)
                .build();

        try {
            var body = restTemplate.exchange(req, String.class).getBody();
            String parsedProductId = searchResponseParser.parseProductId(body, productName);

            return parsedProductId;
        } catch (Exception e) {
            log.error("Error while getting product id", e);
            return StringUtils.EMPTY;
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
}
