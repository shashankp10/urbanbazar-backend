package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class ProductRequest {

    @NotBlank(message = "{product.name.notblank}")
    @Size(max = 100, message = "{product.name.size}")
    @Pattern(regexp = "^[A-Za-z]+(?:[ -][A-Za-z]+)*$", message = "Product name should only have alphabets, spaces, or hyphens")
    private String name;

    @Size(max = 50, message = "{product.brand.size}")
    @NotBlank(message = "{product.brand.notblank}")
    @Pattern(regexp = "^[A-Za-z]+(?:[ -][A-Za-z]+)*$", message = "Brand name should only have alphabets, spaces, or hyphens")
    private String brand;

    @NotNull(message = "{product.categoryId.notnull}")
    @Min(value = 1, message = "{product.categoryId.min}")
    @Positive(message = "Category ID must be positive")
    private Long categoryId;

    @Size(max = 500, message = "{product.description.size}")
    @NotBlank(message = "description cannot be blank")
    private String description;


    private Boolean isCancellable = false;

    private Boolean isReturnable = false;
}
