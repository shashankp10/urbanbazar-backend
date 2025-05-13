package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.CategoryRequest;
import com.bootcamp.urbanbazaar.dto.response.CategoryChainResponse;
import com.bootcamp.urbanbazaar.dto.response.CategoryResponse;
import com.bootcamp.urbanbazaar.dto.response.FilterCategoryResponse;
import com.bootcamp.urbanbazaar.dto.response.LeafCategoryMetadataResponse;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface CategoryService {
    CategoryResponse addNewCategory(CategoryRequest categoryRequest);

    CategoryChainResponse getCategoryById(Long id);

    List<CategoryChainResponse> getAllCategories(Integer pageNo, Integer pageSize, String sortBy, String order, String query);

    CategoryResponse updateCategory(CategoryRequest categoryRequest);

    List<LeafCategoryMetadataResponse> getAllCategoriesForSeller();

    List<CategoryResponse> getAllImmediateChildCategories(Long id);

    List<CategoryResponse> getAllParentCategories();

    FilterCategoryResponse getFilteredCategory(Long id) throws JsonProcessingException;
}