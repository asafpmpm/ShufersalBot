package com.whatsappbot.core.service.capture.impl;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.whatsappbot.core.handler.NavigateHandler;
import com.whatsappbot.core.service.capture.CaptureRequestService;
import com.whatsappbot.domain.dto.CapturedRequestDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Map;

@Log4j2
@Service
@RequiredArgsConstructor
final class CaptureRequestServiceImpl implements CaptureRequestService {

    private final NavigateHandler navigateHandler;

    @Override
    public CapturedRequestDto captureKrogerRequest(final Page page, String captureRequest, String navigateUrl) {
        var capturedRequestDto = new CapturedRequestDto();

        page.onRequest(request -> {
            if (request.url().contains(captureRequest)) {
                Map<String, String> headers = request.headers();
                capturedRequestDto.setCapturedUrl(request.url());
                capturedRequestDto.getHeaders().putAll(headers);

                byte[] body = request.response().body();
                capturedRequestDto.setBody(body);
                page.close();
            }
        });

        try {
            navigateHandler.navigate(navigateUrl, page);
        } catch (PlaywrightException playwrightException) {
            log.info("Page is closed or unloaded");
        }
        return capturedRequestDto;
    }
}
