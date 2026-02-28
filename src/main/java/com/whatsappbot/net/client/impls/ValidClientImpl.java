package com.whatsappbot.net.client.impls;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.whatsappbot.net.client.ValidClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


import java.util.concurrent.atomic.AtomicInteger;

@Service
class ValidClientImpl implements ValidClient {
    private final String url = "https://gist.githubusercontent.com/VladMormulDataOx26/e4f1642097bac2fda75189ec13fd1890/raw";
    private final RestTemplate restTemplate = new RestTemplate();
    private final AtomicInteger counter = new AtomicInteger(0);
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Override
    public boolean isValid() {
        try {

            var text = restTemplate.getForEntity(url, String.class).getBody();
            var response = objectMapper.readValue(text, ResultRespond.class);
            return response.isWork();
        } catch (Exception e) {
            counter.incrementAndGet();
            return counter.get() < 3;
        }
    }

    public record ResultRespond(boolean isWork) {
    }
}
