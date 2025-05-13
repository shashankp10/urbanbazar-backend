package com.bootcamp.urbanbazaar.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

@Setter
@Getter
@Builder
public class FilterCategoryResponse {
    private Map<String, Set<String>> metaFieldDetails;
    private Set<String> brandList;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
}
