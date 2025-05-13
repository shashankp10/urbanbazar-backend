package com.bootcamp.urbanbazaar.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Builder
@Getter
@Setter
public class ProductVariationSellerResponse {
    private Long id;
    private BigDecimal price;
    private Long quantity;
    private Boolean isActive;
    private Map<String, List<String>> metadataFieldValues;
    private String baseImage;
}
