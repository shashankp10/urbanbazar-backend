package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ReactivationRequest {
    @Pattern(
            regexp = "^[\\w.+-]+@([\\w-]+\\.)+[\\w-]{2,4}$",
            message = "{user.email.invalid}"
    )
    @NotBlank(message = "{user.email.blank}")
    private String email;
}
