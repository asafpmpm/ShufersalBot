package com.whatsappbot.config;

import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.whatsappbot.domain.dto.GoogleSheetParams;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Log4j2
@Configuration
@NoArgsConstructor
public class GoogleSheetConfig {

    @Value("${google.sheet.appName}")
    private String appName;

    @Value("${google.sheet.spreadsheetId}")
    private String spreadsheetId;


    @Value("${google.sheet.credentialsFilePath}")
    private String credentialsFilePath;

    @Bean
    public GoogleSheetParams googleSheetParams() {
        return new GoogleSheetParams(appName, spreadsheetId, credentialsFilePath);
    }

    @Bean
    public GoogleCredential getGoogleSheetCredential() {
        GoogleCredential credentials;
        try {
            List<String> scopes = Collections.singletonList(SheetsScopes.SPREADSHEETS);

            credentials = GoogleCredential.fromStream(new FileInputStream(credentialsFilePath))
                    .createScoped(scopes);
        } catch (IOException e) {
            log.warn("Unable to init Google Sheet credential", e);
            throw new RuntimeException(e.getMessage());
        }
        return credentials;
    }
}
