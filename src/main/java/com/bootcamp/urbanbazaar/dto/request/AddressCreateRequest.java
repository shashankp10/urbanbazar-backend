package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
public class AddressCreateRequest {
    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,30}$)[A-Za-z\\s]+$",
            message = "{address.city.invalid}"
    )
    @Size(max = 20, message = "{validation.name.size}")
    @NotBlank(message = "City cannot be blank")
    private String city;

    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,30}$)[A-Za-z\\s]+$",
            message = "{address.state.invalid}"
    )
    @Size(max = 20, message = "{validation.name.size}")
    @NotBlank(message = "State cannot be blank")
    private String state;

    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,30}$)[A-Za-z\\s]+$",
            message = "{address.country.invalid}"
    )
    @Size(max = 20, message = "{validation.country.size}")
    @NotBlank(message = "Country cannot be blank")
    private String country;

    @Pattern(
            regexp = "^(?!\\s*$)(?=.{2,100}$)[A-Za-z0-9\\s,.'-]+$",
            message = "{address.line.invalid}"
    )
    @Size(max = 50, message = "{validation.address.size}")
    @NotBlank(message = "AddressLine cannot be blank")
    private String addressLine;

    @Pattern(
            regexp = "^(?!\\s*$)(?=\\d{5,10}$)\\d+$",
            message = "{address.zipcode.invalid}"
    )
    @Size(max = 10, message = "{validation.name.size}")
    @NotBlank(message = "Zipcode cannot be blank")
    private String zipcode;

    private Boolean isDefault = false;

    @Size(min = 2, message = "{address.label.size}")
    @NotBlank(message = "Label cannot be blank")
    private String label;
}
