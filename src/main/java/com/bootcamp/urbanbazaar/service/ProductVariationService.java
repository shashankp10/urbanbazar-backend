package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.ProductRequest;
import com.bootcamp.urbanbazaar.dto.request.ProductVariationRequest;
import com.bootcamp.urbanbazaar.dto.request.ProductVariationUpdationRequest;
import com.bootcamp.urbanbazaar.dto.response.ProductVariationAllResponse;
import com.bootcamp.urbanbazaar.dto.response.ProductVariationResponse;
import com.bootcamp.urbanbazaar.entity.product.ProductVariation;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface ProductVariationService {

    ProductVariationResponse addNewProductVariation(ProductVariationRequest productVariationRequest) throws JsonProcessingException;

    ProductVariationResponse getProductVariationById(Long productVariationId) throws JsonProcessingException;

    ProductVariationAllResponse getAllProductVariation(Long productId, Integer pageNo, Integer pageSize, String sortBy, String order, String query) throws JsonProcessingException;

    ProductVariationResponse updateProductVariation(Long productVariationId, ProductVariationUpdationRequest productVariationRequest) throws JsonProcessingException;
}
