package com.bootcamp.urbanbazaar.dto.request;

import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValues;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
public class ProductVariationRequest {
    @NotNull(message = "{product.productId.notnull}")
    @Positive(message = "productId must be positive")
    private Long productId;

    @NotNull(message = "{product.price.notnull}")
    @DecimalMin(value = "0.0", inclusive = true, message = "{product.price.decimalMin}")
    private BigDecimal price;

    @NotNull(message = "{product.quantity.notnull}")
    @PositiveOrZero(message = "{product.quantity.positiveOrZero}")
    private Long quantity;


    private Boolean isActive;
    // Allowing null entry, so that I can reuse it in update logic
    private String categoryMetadataField;

    private MultipartFile baseImage;

    private List<MultipartFile> secondaryImages;

}
