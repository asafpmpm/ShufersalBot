package com.whatsappbot.core.service.google;

import java.util.List;

public interface GoogleSheetUploadService {
    void updateSheet(List<List<Object>> values, List<List<Object>> valuesToUpload);
}
