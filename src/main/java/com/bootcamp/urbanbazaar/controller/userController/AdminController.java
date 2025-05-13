package com.bootcamp.urbanbazaar.controller.userController;

import com.bootcamp.urbanbazaar.dto.response.CustomerResponse;
import com.bootcamp.urbanbazaar.dto.response.SellerResponse;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.exception.entity.SuccessResponse;
import com.bootcamp.urbanbazaar.service.AdminService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Validated
public class AdminController {

    private final AdminService adminService;
    private final MessageSource messageSource;

    @GetMapping("/get/all-customers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllCustomers(@RequestParam(defaultValue = "0")
                                                           @Min(value = 0, message = "{error.page.number.min}")
                                                           @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                       @RequestParam(defaultValue = "10")
                                                            @Min(value = 1, message = "{error.page.size.min}")
                                                            @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                       @RequestParam(defaultValue = "id") String sortBy,
                                                       @RequestParam(required = false) String email) { // No validation for email so that admin can search easily
        Locale locale = LocaleContextHolder.getLocale();
        if (email != null) {
            email = email.trim();
             if (!email.matches("^[a-zA-Z0-9@.]+$")) {
                throw new IllegalArgumentException(messageSource.getMessage("message.invalid.email.special.char", null, locale));
            }
        }

        List<String> whiteListedFields = Arrays.asList("id", "email", "firstName", "lastName");
        if (!whiteListedFields.contains(sortBy.trim())) {
            throw new IllegalArgumentException(messageSource.getMessage("message.invalid.parameter", null, locale));
        }
        List<CustomerResponse> data = adminService.getAllCustomers(pageNo, pageSize, sortBy, email);
        ApiResponse response = ApiResponse.builder().status(HttpStatus.OK.value()).data(data).message(messageSource.getMessage("message.list.customer", null, locale)).build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/get/all-sellers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllSeller(@RequestParam(defaultValue = "0")
                                                        @Min(value = 0, message = "{error.page.number.min}")
                                                        @Max(value = 500, message = "{error.page.max}") Integer pageNo,
                                                    @RequestParam(defaultValue = "10")
                                                        @Min(value = 1, message = "{error.page.size.min}")
                                                        @Max(value = 20, message = "{error.page.size.max}") Integer pageSize,
                                                    @RequestParam(defaultValue = "id") String sortBy,
                                                    @RequestParam(required = false) String email) {
        Locale locale = LocaleContextHolder.getLocale();
        List<String> whiteListedFields = Arrays.asList("id", "email", "firstName", "lastName");
        if (!whiteListedFields.contains(sortBy)) {
            throw new IllegalArgumentException(messageSource.getMessage("message.invalid.parameter", null, locale));
        }
        List<SellerResponse> data = adminService.getAllSeller(pageNo, pageSize, sortBy, email);
        ApiResponse response = ApiResponse.builder().status(HttpStatus.OK.value()).data(data).message(messageSource.getMessage("message.list.seller", null, locale)).build();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/active-status/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuccessResponse> activateUser(@PathVariable
                                                            @Min(value = 1, message = "{error.id.size}") Long id,
                                                        @RequestParam(defaultValue = "true") Boolean isActive) {
        String message = adminService.updateActivateStatus(id, isActive);
        SuccessResponse response = SuccessResponse.builder().status(HttpStatus.OK.value()).message(message).build();
        return ResponseEntity.ok(response);
    }


}
