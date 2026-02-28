package com.whatsappbot.core.facade;

import com.whatsappbot.core.service.google.GoogleSheetFetchService;
import com.whatsappbot.core.service.google.GoogleSheetUploadService;
import com.whatsappbot.domain.entity.ShuferalUserData;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Log4j2
@Component
@RequiredArgsConstructor
public class GoogleSheetFacade implements AutoCloseable {
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private final GoogleSheetFetchService googleSheetFetchService;

    private final GoogleSheetUploadService googleSheetUploadService;

    public void processFeedBack(final ShuferalUserData userData, final String feedBack) {
        if (Objects.isNull(userData)) {
            log.warn("Unable to process feedback because user data is null");
            return;
        }

        asyncProcessFeedBack(userData, feedBack);
    }

    private void asyncProcessFeedBack(final ShuferalUserData userData, final String feedBack) {
        executorService.submit(() ->{
            List<Object> data= new ArrayList<>();
            data.add(userData.getId());
            data.add(feedBack);

            List<List<Object>> dataToUpload = new ArrayList<>();
            dataToUpload.add(data);

            try {
                List<List<Object>> dataFromSheet = googleSheetFetchService.getDataFromSheet("Sheet1");
                googleSheetUploadService.updateSheet(dataFromSheet, dataToUpload);
            } catch (Exception e) {
                log.warn("Unable to process feedback, something went wrong", e);
            }
        });
    }

    @Override
    public void close() throws Exception {
        executorService.shutdown();
    }
}
