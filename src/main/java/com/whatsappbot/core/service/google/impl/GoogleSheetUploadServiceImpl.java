package com.whatsappbot.core.service.google.impl;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.whatsappbot.config.configurer.GoogleSheetConfigurer;
import com.whatsappbot.core.service.google.GoogleSheetUploadService;
import com.whatsappbot.domain.dto.GoogleSheetParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
final class GoogleSheetUploadServiceImpl implements GoogleSheetUploadService {

    private final GoogleSheetParams googleSheetParams;

    private final GoogleSheetConfigurer googleSheetConfigurer;

    @Override
    public void updateSheet(List<List<Object>> values, List<List<Object>> valuesToUpload) {
        Sheets sheetsService = googleSheetConfigurer.getSheetsService();

        int firstFreeRow = values != null && !values.isEmpty() ? values.size() + 2 : 2;
        String updateRange = "Sheet1!A" + firstFreeRow + ":" + "B" + firstFreeRow;

        ValueRange body = new ValueRange().setValues(valuesToUpload);

        try {
            sheetsService.spreadsheets().values()
                    .update(googleSheetParams.getSpreadsheetId(), updateRange, body)
                    .setValueInputOption("RAW")
                    .execute();
        } catch (IOException e) {
            log.warn("Unable to write data to the sheet", e);
            throw new RuntimeException(e);
        }
    }
}
