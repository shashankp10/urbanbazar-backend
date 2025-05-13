package com.bootcamp.urbanbazaar.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CategoryChainResponse {
    private Long id;
    private String name;
    private List<CategoryResponse> parentCategory;
    private List<CategoryResponse> childCategory;
    private List<MetadataFieldResponse> metadataFieldValues;
}
