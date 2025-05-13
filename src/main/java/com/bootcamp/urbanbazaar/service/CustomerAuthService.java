package com.bootcamp.urbanbazaar.service;

import com.bootcamp.urbanbazaar.dto.request.CustomerRegistrationRequest;
import com.bootcamp.urbanbazaar.dto.request.LoginRequest;
import com.bootcamp.urbanbazaar.dto.response.CustomerRegistrationResponse;
import com.bootcamp.urbanbazaar.dto.response.LoginResponse;
import com.bootcamp.urbanbazaar.dto.response.LogoutResponse;
import com.bootcamp.urbanbazaar.dto.response.RefreshTokenResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface CustomerAuthService {
    CustomerRegistrationResponse registerCustomer(CustomerRegistrationRequest request);

    String activateCustomer(String token);

    String reactivateCustomer(String email);

    String forgotPassword(String email);

    String resetPassword(String token, String password, String confirmPassword);

    LoginResponse userLogin(LoginRequest loginRequest);

    RefreshTokenResponse refreshToken(String refreshToken);

    LogoutResponse userLogout(HttpServletRequest request);
}
