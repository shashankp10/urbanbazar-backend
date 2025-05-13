package com.bootcamp.urbanbazaar.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder
public class ProductVariationAllResponse {
    private ProductResponse parentProduct;
    private List<ProductVariationSellerResponse> productVariationResponses;
}
