package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.AddressRequest;
import com.bootcamp.urbanbazaar.dto.request.ProfileRequest;
import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.dto.response.ProfileResponse;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    ProfileResponse viewProfile();

    ProfileResponse updateProfile(ProfileRequest profileRequest, MultipartFile profileImage);

    String updatePassword(String password, String confirmPassword);

    AddressResponse updateAddress(String id, AddressRequest addressRequest);

    AddressResponse updateAddress(AddressRequest addressRequest);
}
