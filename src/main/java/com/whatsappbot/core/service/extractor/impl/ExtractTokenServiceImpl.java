package com.whatsappbot.core.service.extractor.impl;

import com.whatsappbot.common.data.BrowserSession;
import com.whatsappbot.core.service.capture.CaptureRequestService;
import com.whatsappbot.core.service.extractor.ExtractTokenService;
import com.whatsappbot.domain.dto.CapturedRequestDto;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Log4j2
@Service
@RequiredArgsConstructor
final class ExtractTokenServiceImpl implements ExtractTokenService {

    private final CaptureRequestService captureRequestService;

    private final CsrfTokenExtractor csrfTokenExtractor;

    @Override
    public ExtractedRequestDataDto extractToken(final BrowserSession browserSession) {
        CapturedRequestDto capturedRequestDto = captureRequestService.captureKrogerRequest(browserSession.getNewpage(), "https://www.shufersal.co.il/online/he/search?text",
                "https://www.shufersal.co.il/online/he/search?text=ווֹדקָה");

        byte[] body = capturedRequestDto.getBody();
        String jsonString = new String(body, StandardCharsets.UTF_8);

        String extractedToken = csrfTokenExtractor.extractToken(jsonString);

        return new ExtractedRequestDataDto()
                .setToken(extractedToken)
                .setHeaders(capturedRequestDto.getHeaders());
    }
}
