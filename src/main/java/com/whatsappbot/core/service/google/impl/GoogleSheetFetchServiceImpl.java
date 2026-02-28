package com.whatsappbot.core.service.google.impl;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.whatsappbot.config.configurer.GoogleSheetConfigurer;
import com.whatsappbot.core.service.google.GoogleSheetFetchService;
import com.whatsappbot.domain.dto.GoogleSheetParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Log4j2
@Service
@RequiredArgsConstructor
final class GoogleSheetFetchServiceImpl implements GoogleSheetFetchService {

    private final GoogleSheetParams googleSheetParams;

    private final GoogleSheetConfigurer googleSheetConfigurer;

    @Override
    public List<List<Object>> getDataFromSheet(String sheetName) {
        Sheets sheetsService = googleSheetConfigurer.getSheetsService();

        String spreadsheetId = googleSheetParams.getSpreadsheetId();
        String range = sheetName + "!A2:B";
        ValueRange response;

        try {
            response = sheetsService.spreadsheets()
                    .values()
                    .get(spreadsheetId, range)
                    .execute();
        } catch (IOException e) {
            log.warn("Unable get data from sheet, SPREAD SHEET ID: {}, SHEET NAME: {}", spreadsheetId, sheetName);
            throw new RuntimeException(e.getMessage());
        }

        List<List<Object>> values = response.getValues();
        return Objects.isNull(values) ? new ArrayList<>() : values;
    }
}
