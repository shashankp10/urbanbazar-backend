package com.bootcamp.urbanbazaar.dto.response;


import com.bootcamp.urbanbazaar.entity.category.Category;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder
public class CustomerProductResponse {
    private Long id;
    private String name;
    private String brand;
    private String description;
    private Boolean isCancellable;
    private Boolean isReturnable;
    private CategoryResponse category;
    private List<ProductVariationResponse> productVariationList;

}
