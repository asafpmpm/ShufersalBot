package com.whatsappbot.core.service.extractor;

import com.whatsappbot.common.data.BrowserSession;
import com.whatsappbot.domain.dto.ExtractedRequestDataDto;

public interface ExtractTokenService {
    ExtractedRequestDataDto extractToken(BrowserSession browserSession);
}
