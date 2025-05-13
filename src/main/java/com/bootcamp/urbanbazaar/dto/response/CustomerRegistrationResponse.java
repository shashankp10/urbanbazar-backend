package com.bootcamp.urbanbazaar.dto.response;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class CustomerRegistrationResponse {
    private String email;
    private String firstName;
    private String middleName;
    private String lastName;
    private String contact;
}
