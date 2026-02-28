package com.whatsappbot.core.service.holder;

import com.whatsappbot.common.data.BrowserSession;
import lombok.Data;
import org.springframework.stereotype.Component;

@Component
@Data
public class BrowserSessionHolder {

    private BrowserSession browserSession;
}
