package com.whatsappbot.core.service.capture;

import com.microsoft.playwright.Page;
import com.whatsappbot.domain.dto.CapturedRequestDto;

public interface CaptureRequestService {
    CapturedRequestDto captureKrogerRequest(Page page, String captureRequest, String navigateUrl);
}
