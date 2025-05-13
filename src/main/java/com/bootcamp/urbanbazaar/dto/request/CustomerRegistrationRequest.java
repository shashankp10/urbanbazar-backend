package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerRegistrationRequest {
    @Pattern(
            regexp = "^[\\w.+-]+@([\\w-]+\\.)+[\\w-]{2,4}$",
            message = "{user.email.invalid}"
    )
    @NotBlank(message = "{user.email.required}")
    private String email;

    @NotBlank(message = "{user.firstName.required}")
    @Pattern(
            regexp = "^[a-zA-Z]{2,30}$",
            message = "{user.name.pattern}"
    )
    private String firstName;

    @Pattern(
            regexp = "^[a-zA-Z]{2,30}$",
            message = "{user.name.pattern}"
    )
    private String middleName;


    @NotBlank(message = "{user.lastName.required}")
    @Pattern(
            regexp = "^[a-zA-Z]{2,30}$",
            message = "{user.name.pattern}"
    )
    private String lastName;

    @NotBlank(message = "{user.password.required}")
    @Size(min = 8, max = 15, message = "{user.password.size}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,15}$",
            message = "{user.password.pattern}"
    )
    private String password;


    @NotBlank(message = "{user.confirmPassword.required}")
    private String confirmPassword;

    @Pattern(
            regexp = "^(\\+\\d{1,3}[- ]?)?(\\d{10}|\\d{3}[- ]?\\d{3}[- ]?\\d{4})$",
            message = "{user.contact.invalid}"
    )
    private String contact;
}
