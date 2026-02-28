package com.whatsappbot.config.configurer;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.whatsappbot.domain.dto.GoogleSheetParams;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GoogleSheetConfigurer {

    private final GoogleSheetParams googleSheetParams;

    private final GoogleCredential getGoogleCredential;

    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    @SneakyThrows
    public Sheets getSheetsService() {
        return new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JSON_FACTORY,
                getGoogleCredential)
                .setApplicationName(googleSheetParams.getAppName())
                .build();
    }
}
