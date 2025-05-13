package com.bootcamp.urbanbazaar.dto.response;

import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValuesId;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class MetadataFieldResponse {
    private CategoryMetadataFieldValuesId id;
    private Long metadataFieldId;
    private String metaFieldValue;
}
