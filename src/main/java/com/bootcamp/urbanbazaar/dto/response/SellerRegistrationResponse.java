package com.bootcamp.urbanbazaar.dto.response;

import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerRegistrationResponse {
    private String email;
    private String firstName;
    private String middleName;
    private String lastName;
    private String gst;
    private String companyContact;
    private String companyName;
    private AddressResponse companyAddress;
}
