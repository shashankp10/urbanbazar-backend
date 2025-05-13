package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Builder
@Setter
@Getter
public class MetadataFieldRequest {
    private Long metadataFieldId;

    @NotBlank(message = "Meta field value cannot be blank")
    private List<String> metadataFieldValue;
}
