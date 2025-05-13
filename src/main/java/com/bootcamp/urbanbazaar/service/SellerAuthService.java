package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.SellerRegistrationRequest;
import com.bootcamp.urbanbazaar.dto.response.SellerRegistrationResponse;


public interface SellerAuthService {
    SellerRegistrationResponse sellerRegister(SellerRegistrationRequest request);
}
