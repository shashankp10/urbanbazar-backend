package com.bootcamp.urbanbazaar.dto.request;

import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.entity.user.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProfileRequest {
    @Size(max = 50, message = "{validation.name.size}")
    @Pattern(regexp = "^[A-Za-z]+$", message = "First name should have only alphabets allowed, no spaces")
    private String firstName;

    @Size(max = 50, message = "{validation.name.size}")
    @Pattern(regexp = "^[A-Za-z]+$", message = "Middle name should have only alphabets allowed, no spaces")
    private String middleName;

    @Size(max = 50, message = "{validation.name.size}")
    @Pattern(regexp = "^[A-Za-z]+$", message = "Last name should have only alphabets allowed, no spaces")
    private String lastName;

    @Pattern(
            regexp = "^\\+?[0-9]{1,4}[\\s-]?(\\(?\\d+\\)?[\\s-]?)*\\d+$",
            message = "{user.contact.invalid}"
    )
    private String contact;

    @Pattern(regexp = "^$|^\\d{2}[A-Z]{5}\\d{4}[A-Z]{1}[A-Z\\d]{1}[Z]{1}[A-Z\\d]{1}$", message = "{validation.gst.pattern}")
    private String gst;

    @Valid
    private AddressRequest address;

    @Size(max = 100, message = "{validation.company.name.size}")
    @Pattern(regexp = "^[A-Za-z]+$", message = "Company name should have only alphabets allowed, no spaces")
    private String companyName;

    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?(\\d{10}|\\d{3}[- ]?\\d{3}[- ]?\\d{4})$", message = "{seller.companyContact.invalid}")
    private String companyContact;
}
