package com.bootcamp.urbanbazaar.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.UUID;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddressResponse {
    private UUID id;
    private String city;
    private String state;
    private String country;
    private String addressLine;
    private String zipcode;
    private Boolean isDefault;
    private String label;
}
