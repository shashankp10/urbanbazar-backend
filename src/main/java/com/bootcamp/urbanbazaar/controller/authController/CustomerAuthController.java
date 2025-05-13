package com.bootcamp.urbanbazaar.controller.authController;

import com.bootcamp.urbanbazaar.dto.request.CustomerRegistrationRequest;
import com.bootcamp.urbanbazaar.dto.request.ForgetPasswordRequest;
import com.bootcamp.urbanbazaar.dto.request.ReactivationRequest;
import com.bootcamp.urbanbazaar.dto.request.ResetPasswordRequest;
import com.bootcamp.urbanbazaar.dto.response.CustomerRegistrationResponse;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.exception.entity.SuccessResponse;
import com.bootcamp.urbanbazaar.service.CustomerAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;


@RestController
@RequestMapping("/api/auth/customer")
@RequiredArgsConstructor
@Slf4j
public class CustomerAuthController {

    private final MessageSource messageSource;
    private final CustomerAuthService customerAuthService;

    // Feature 1 : Task 1 --> API to register the customer [Register APIs]
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerCustomer(@Valid @RequestBody CustomerRegistrationRequest request) {
        log.info("Received registration request for email: {}", request.getEmail());
        CustomerRegistrationResponse userData = customerAuthService.registerCustomer(request);
        Locale locale = LocaleContextHolder.getLocale();
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .data(userData)
                .message(messageSource.getMessage("message.user.register.successfully", null, locale))
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);

    }

    // Feature 1 : Task 2 --> API to activate the customer [Register APIs]
    @PutMapping("/activate")
    public ResponseEntity<SuccessResponse> activateCustomer(@RequestParam String token) {
        String message = customerAuthService.activateCustomer(token);
        SuccessResponse response = SuccessResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);


    }

    // Feature 1 : Task 3 --> API to re-activate the customer [Register APIs]
    @PostMapping("/re-active")
    public ResponseEntity<SuccessResponse> reactivateCustomer(@Valid @RequestBody ReactivationRequest reactivationRequest) {
        log.info("Received reactivation request for email: {}", reactivationRequest.getEmail());
        String message = customerAuthService.reactivateCustomer(reactivationRequest.getEmail());
        SuccessResponse response = SuccessResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    // Feature 1 : API to receive a token based URL [Forgot Password APIs]
    @PostMapping("/forgot-password")
    public ResponseEntity<SuccessResponse> forgotPassword(@Valid @RequestBody ForgetPasswordRequest forgetPasswordRequest) {
        String message = customerAuthService.forgotPassword(forgetPasswordRequest.getEmail());
        SuccessResponse response = SuccessResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);

    }

    // Feature 2 : API to reset the password using the token [Forgot Password APIs]
    @PatchMapping("/reset-password")
    public ResponseEntity<SuccessResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest, @RequestParam String token) {
        String message = customerAuthService.resetPassword(token, resetPasswordRequest.getPassword(), resetPasswordRequest.getConfirmPassword());
        SuccessResponse response = SuccessResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
