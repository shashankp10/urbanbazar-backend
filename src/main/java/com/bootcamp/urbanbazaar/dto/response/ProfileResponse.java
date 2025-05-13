package com.bootcamp.urbanbazaar.dto.response;

import com.bootcamp.urbanbazaar.entity.user.Address;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Builder
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfileResponse {
    private Long id;
    private String firstName;
    private String middleName;
    private String lastName;
    private String imageUrl;
    private String contact;
    private Boolean isActive;

    private String gst;
    private AddressResponse address;
    private String companyName;
    private String companyContact;
}
