package com.bootcamp.urbanbazaar.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CategoryMetadataFieldValuesRequest {
    private Long categoryId;
    private List<MetadataFieldRequest> metadataFieldValues;

}
