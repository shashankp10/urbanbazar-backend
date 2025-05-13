package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForgetPasswordRequest {
    @Pattern(
            regexp = "^[\\w.+-]+@([\\w-]+\\.)+[\\w-]{2,4}$",
            message = "{user.email.invalid}"
    )
    @NotBlank(message = "{user.email.required}")
    private String email;
}
