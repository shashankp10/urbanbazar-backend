package com.bootcamp.urbanbazaar.controller.authController;

import com.bootcamp.urbanbazaar.dto.response.LogoutResponse;
import com.bootcamp.urbanbazaar.exception.entity.SuccessResponse;
import com.bootcamp.urbanbazaar.service.impl.CustomerAuthServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class LogoutController {

    private final CustomerAuthServiceImpl customerAuthServiceImpl;

    // Feature 2 : API to logout from system [Login/Logout APIs]
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_SELLER', 'ROLE_CUSTOMER')")
    @PostMapping("/logout")
    public ResponseEntity<SuccessResponse> adminLogout(HttpServletRequest request) {
        LogoutResponse logoutResponse = customerAuthServiceImpl.userLogout(request);
        SuccessResponse response = SuccessResponse.builder()
                .status(HttpStatus.OK.value())
                .message(logoutResponse.getMessage())
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}

