package com.whatsappbot.domain.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class GoogleSheetParams {
    private final String appName;

    private final String spreadsheetId;

    private final String credPath;
}
