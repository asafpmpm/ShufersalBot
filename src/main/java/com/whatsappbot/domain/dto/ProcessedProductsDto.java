package com.whatsappbot.domain.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ProcessedProductsDto {

    private List<String> productsDescriptions = new ArrayList<>();

    private String price;

    private String message;

    private String cartLink;

    private double tempPrice;

    private List<String> missedProducts = new ArrayList<>();
}
