package com.bootcamp.urbanbazaar.controller.authController;

import com.bootcamp.urbanbazaar.dto.request.LoginRequest;
import com.bootcamp.urbanbazaar.dto.request.RefreshTokenRequest;
import com.bootcamp.urbanbazaar.dto.response.LoginResponse;
import com.bootcamp.urbanbazaar.dto.response.RefreshTokenResponse;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.service.impl.CustomerAuthServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class LoginController {

    private final CustomerAuthServiceImpl customerAuthServiceImpl;
    private final MessageSource messageSource;

    // Feature 1 : API to login into system [Login/Logout APIs]
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> customerLogin(@Valid @RequestBody LoginRequest customerLoginRequest) {
        Locale locale = LocaleContextHolder.getLocale();
        LoginResponse data = customerAuthServiceImpl.userLogin(customerLoginRequest);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .data(data)
                .message(messageSource.getMessage("message.login", null, locale))
                .build();
        return ResponseEntity.ok(response);
    }

    // Bonus Feature : Refresh token [Login/Logout APIs]
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshToken) {
        RefreshTokenResponse loginResponse = customerAuthServiceImpl.refreshToken(refreshToken.getToken());
        Locale locale = LocaleContextHolder.getLocale();
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.new.token", null, locale))
                .data(loginResponse)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
