package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.AddressCreateRequest;
import com.bootcamp.urbanbazaar.dto.request.AddressRequest;
import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.entity.user.Address;

import java.util.Set;

public interface CustomerService {
    Set<AddressResponse> viewAllAddresses();

    AddressResponse addNewAddress(AddressCreateRequest addressCreateRequest);

    String deleteAddress(String id);
}
