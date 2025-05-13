package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CategoryMetadataFieldRequest {
    private Long id;

    @Pattern(regexp = "^[A-Za-z]+(?:[\\s-][A-Za-z]+)*$", message = "Meta field should only have alphabets, spaces, or hyphens")
    private String metadataFieldName;

}
