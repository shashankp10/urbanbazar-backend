package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.response.CustomerResponse;
import com.bootcamp.urbanbazaar.dto.response.SellerResponse;

import java.util.List;

public interface AdminService {

    List<CustomerResponse> getAllCustomers(Integer pageNo, Integer pageSize, String sortBy, String email);

    List<SellerResponse> getAllSeller(Integer pageNo, Integer pageSize, String sortBy, String email);

    String updateActivateStatus(Long id, Boolean isActive);

}
