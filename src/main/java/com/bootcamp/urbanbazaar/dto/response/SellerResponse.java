package com.bootcamp.urbanbazaar.dto.response;

import com.bootcamp.urbanbazaar.entity.user.Address;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class SellerResponse {

    private Long id;
    private String fullName;
    private Boolean isActive;
    private String email;
    private String companyName;
    private AddressResponse companyAddress;
    private String companyContact;
}
