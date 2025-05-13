package com.bootcamp.urbanbazaar.controller.authController;

import com.bootcamp.urbanbazaar.dto.request.SellerRegistrationRequest;
import com.bootcamp.urbanbazaar.dto.response.SellerRegistrationResponse;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.service.SellerAuthService;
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
@RequestMapping("/api/auth/seller")
@RequiredArgsConstructor
public class SellerAuthController {

    private final SellerAuthService sellerAuthService;
    private final MessageSource messageSource;

    // Feature 2 : Task 1 --> API to activate the customer [Register APIs]
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerSeller(@Valid @RequestBody SellerRegistrationRequest request) {
        Locale locale = LocaleContextHolder.getLocale();
        SellerRegistrationResponse sellerRegistrationResponse = sellerAuthService.sellerRegister(request);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.CREATED.value())
                .message(messageSource.getMessage("message.register.seller.success", null, locale))
                .data(sellerRegistrationResponse)
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
