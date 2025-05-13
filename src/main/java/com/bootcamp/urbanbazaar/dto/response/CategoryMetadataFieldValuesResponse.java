package com.bootcamp.urbanbazaar.dto.response;

import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValuesId;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class CategoryMetadataFieldValuesResponse {
    private Long categoryId;
    private List<MetadataFieldResponse> metadataFieldResponseList;
}
