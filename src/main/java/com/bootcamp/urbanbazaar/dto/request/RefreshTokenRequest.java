package com.bootcamp.urbanbazaar.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RefreshTokenRequest {
    @NotBlank(message = "{auth.token.blank}")
    private String token;
}
