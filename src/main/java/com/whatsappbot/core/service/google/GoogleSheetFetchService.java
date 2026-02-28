package com.whatsappbot.core.service.google;

import java.util.List;

public interface GoogleSheetFetchService {
    List<List<Object>> getDataFromSheet(String sheetName);
}
