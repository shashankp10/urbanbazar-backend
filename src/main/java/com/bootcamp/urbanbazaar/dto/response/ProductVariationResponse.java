package com.bootcamp.urbanbazaar.dto.response;

import com.bootcamp.urbanbazaar.entity.category.Category;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValues;
import com.bootcamp.urbanbazaar.entity.product.Product;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Setter
@Getter
@Builder
public class ProductVariationResponse {
    private Long id;
    private ProductResponse parentProduct;
    private BigDecimal price;
    private Long quantity;
    private Boolean isActive;
    private Map<String, List<String>> jsonMetadataField;
    private ProductImageResponse images;

}
