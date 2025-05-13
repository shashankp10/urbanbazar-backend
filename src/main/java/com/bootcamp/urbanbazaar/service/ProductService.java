package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.ProductRequest;
import com.bootcamp.urbanbazaar.dto.request.ProductUpdateRequest;
import com.bootcamp.urbanbazaar.dto.response.CustomerProductResponse;
import com.bootcamp.urbanbazaar.dto.response.ProductResponse;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface ProductService {
    ProductResponse addNewProduct(ProductRequest productRequest);

    String updateProductActivationStatus(Long productId, String status);

    ProductResponse getProductById(Long productId);

    List<ProductResponse> getAllProduct(Integer pageNo, Integer pageSize, String sortBy, String order, String query);

    String deleteProductById(Long productId);

    ProductResponse updateProduct(Long productId, ProductUpdateRequest productRequest);

    CustomerProductResponse getProductByIdForCustomer(Long productId) throws JsonProcessingException;

    List<List<CustomerProductResponse>> getAllProductByCategoryId(Integer pageNo, Integer pageSize, String sortBy, String order, String query, Long categoryId) throws JsonProcessingException;

    CustomerProductResponse getProductByIdForAdmin(Long productId) throws JsonProcessingException;

    List<CustomerProductResponse> getAllProducts(Integer pageNo, Integer pageSize, String sortBy, String order, String query) throws JsonProcessingException;

    List<ProductResponse> getSimilarProduct(Integer pageNo, Integer pageSize, String sortBy, String order, /* String query */ Long productId) throws JsonProcessingException;
}
