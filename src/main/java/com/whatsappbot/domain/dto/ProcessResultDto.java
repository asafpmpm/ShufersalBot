package com.whatsappbot.domain.dto;

import lombok.Data;

@Data
public class ProcessResultDto {

    private String message;

    private boolean isException = false;

    private String context;
}
