package com.whatsappbot.domain.dto;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class ProductDto {

    private String productName;

    private Integer productCount;

    private String productId;

}
