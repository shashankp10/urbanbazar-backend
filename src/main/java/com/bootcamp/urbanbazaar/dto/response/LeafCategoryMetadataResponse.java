package com.bootcamp.urbanbazaar.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class LeafCategoryMetadataResponse {
    private Long categoryId;
    private String categoryName;
    private List<CategoryMetadataFieldValuesResponse> metadata;
    private List<CategoryResponse> parentCategoryChain;
}
