package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ResetPasswordRequest {
    @NotBlank(message = "{user.password.required}")
    @Size(min = 8, max = 15, message = "{user.password.size}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
            message = "{user.password.pattern}"
    )
    private String password;

    @NotBlank(message = "{user.confirmPassword.required}")
    @Size(min = 8, max = 15, message = "{user.password.size}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
            message = "{user.password.pattern}"
    )
    private String confirmPassword;

}
