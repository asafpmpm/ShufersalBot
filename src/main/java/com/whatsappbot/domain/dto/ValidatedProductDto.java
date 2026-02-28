package com.whatsappbot.domain.dto;

import lombok.Data;

import java.util.Collection;

@Data
public class ValidatedProductDto {

    private String message;

    private boolean valid;

    private Collection<ProductDto> products;
}
