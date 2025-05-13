package com.bootcamp.urbanbazaar.controller.userController;

import com.bootcamp.urbanbazaar.dto.request.AddressCreateRequest;
import com.bootcamp.urbanbazaar.dto.request.AddressRequest;
import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.entity.user.Address;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.exception.entity.SuccessResponse;
import com.bootcamp.urbanbazaar.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final MessageSource messageSource;

    // view all addresses
    @GetMapping("/address/view-all")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse> viewAllAddresses() {
        Set<AddressResponse> data = customerService.viewAllAddresses();
        Locale locale = LocaleContextHolder.getLocale();
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .data(data)
                .message(messageSource.getMessage("message.profile.list.customer", null, locale))
                .build();
        return ResponseEntity.ok(response);
    }

    // add new address
    @PostMapping("/address/add")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse> addNewAddress(@Valid @RequestBody AddressCreateRequest addressRequest) {
        Locale locale = LocaleContextHolder.getLocale();
        AddressResponse data = customerService.addNewAddress(addressRequest);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.CREATED.value())
                .message(messageSource.getMessage("message.add.address", null, locale))
                .data(data)
                .message(messageSource.getMessage("message.new.address.customer", null, locale))
                .build();
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // delete address by id
    @DeleteMapping("/address/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<SuccessResponse> deleteAddress(@PathVariable String id) {
        String message = customerService.deleteAddress(id);
        SuccessResponse response = SuccessResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .build();
        return ResponseEntity.ok(response);
    }

}
