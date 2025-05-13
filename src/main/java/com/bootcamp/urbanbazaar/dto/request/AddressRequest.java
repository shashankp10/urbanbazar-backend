package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class AddressRequest {
    // Null values are allowed as I want to keep it optional for the user to set the field
    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,30}$)[A-Za-z\\s]+$",
            message = "{address.city.invalid}"
    )
    @Size(max = 20, message = "{validation.name.size}")
    private String city;

    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,30}$)[A-Za-z\\s]+$",
            message = "{address.state.invalid}"
    )
    @Size(max = 20, message = "{validation.name.size}")
    private String state;

    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,30}$)[A-Za-z\\s]+$",
            message = "{address.country.invalid}"
    )
    @Size(max = 20, message = "{validation.name.size}")
    private String country;

    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,100}$)[A-Za-z0-9\\s,.'-]+$",
            message = "{address.line.invalid}"
    )
    @Size(max = 20, message = "{validation.name.size}")
    private String addressLine;

    @Pattern(
            regexp = "^(?!\\s*$)(?=\\d{5,10}$)\\d+$",
            message = "{address.zipcode.invalid}"
    )
    @Size(max = 10, message = "{validation.name.size}")
    private String zipcode;

    private Boolean isDefault = false;

    @Size(min = 2, message = "{address.label.size}")
    private String label;

}
