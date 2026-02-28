package com.whatsappbot.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.Map;

@Accessors(chain = true)
@Data
public class ExtractedRequestDataDto {

    private Map<String, String> headers = new HashMap<>();

    private String token;
}
