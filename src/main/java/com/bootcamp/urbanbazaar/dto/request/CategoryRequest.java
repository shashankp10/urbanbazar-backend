package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CategoryRequest {
    private Long id;

    @NotBlank(message = "{category.name.notblank}")
    @Pattern(regexp = "^[A-Za-z]+(?:[ -][A-Za-z]+)*$", message = "Category name should only have alphabets, spaces, or hyphens")
    private String name;

    private Long parentCategoryId;
}
