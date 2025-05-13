package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.CategoryMetadataFieldRequest;
import com.bootcamp.urbanbazaar.dto.response.CategoryMetadataFieldResponse;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataField;

import java.util.List;

public interface CategoryMetaDataFieldService {

    CategoryMetadataFieldResponse addMetadataField(CategoryMetadataFieldRequest metadataFieldName);
    List<CategoryMetadataFieldResponse> getAllMetadataField(Integer pageNo, Integer pageSize, String sortBy, String order, String query);
}
