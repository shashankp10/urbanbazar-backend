package com.bootcamp.urbanbazaar.dto.request;

import com.bootcamp.urbanbazaar.entity.user.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SellerRegistrationRequest {
    @Pattern(
            regexp = "^[\\w.+-]+@([\\w-]+\\.)+[\\w-]{2,4}$",
            message = "{user.email.invalid}"
    )
    @NotBlank(message = "{seller.email.required}")
    private String email;

    @NotBlank(message = "{seller.password.required}")
    @Size(min = 8, max = 15, message = "{seller.password.size}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
            message = "{seller.password.pattern}"
    )
    private String password;

    @NotBlank(message = "{seller.confirmPassword.required}")
    private String confirmPassword;

    @NotBlank(message = "{seller.gst.required}")
    @Pattern(
            regexp = "^([0][1-9]|[1-2][0-9]|[3][0-7])[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$",
            message = "{seller.gst.invalid}"
    )
    private String gst;

    @NotBlank(message = "{seller.companyName.required}")
    @Size(min = 3, max = 30, message = "{seller.companyName.size}")
    private String companyName;

    @NotNull(message = "{seller.companyAddress.required}")
    @Valid
    private AddressCreateRequest companyAddress;

    @NotBlank(message = "{seller.companyContact.required}")
    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?(\\d{10}|\\d{3}[- ]?\\d{3}[- ]?\\d{4})$",
            message = "{seller.companyContact.invalid}"
    )
    private String companyContact;

    @NotBlank(message = "{seller.firstName.required}")
    @Pattern(
            regexp = "^[a-zA-Z]{2,30}$",
            message = "{seller.name.pattern}"
    )
    private String firstName;

    @NotBlank(message = "{seller.lastName.required}")
    @Pattern(
            regexp = "^[a-zA-Z]{2,30}$",
            message = "{seller.name.pattern}"
    )
    private String lastName;

    @Pattern(
            regexp = "^[a-zA-Z]{2,30}$",
            message = "{seller.name.pattern}"
    )
    private String middleName;
}
