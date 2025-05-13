package com.bootcamp.urbanbazaar.controller.userController;

import com.bootcamp.urbanbazaar.dto.request.AddressRequest;
import com.bootcamp.urbanbazaar.dto.request.ProfileRequest;
import com.bootcamp.urbanbazaar.dto.request.ResetPasswordRequest;
import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.dto.response.ProfileResponse;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.entity.ApiResponse;
import com.bootcamp.urbanbazaar.exception.entity.SuccessResponse;
import com.bootcamp.urbanbazaar.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
@Slf4j
public class UserController {

    private final UserService userService;
    private final MessageSource messageSource;

    @PreAuthorize("hasAnyRole('ROLE_SELLER', 'ROLE_CUSTOMER')")
    @GetMapping("/view-profile")
    public ResponseEntity<ApiResponse> viewProfile() {
        ProfileResponse data = userService.viewProfile();
        Locale locale = LocaleContextHolder.getLocale();
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.profile.details", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ROLE_SELLER', 'ROLE_CUSTOMER','ROLE_ADMIN')")
    @PutMapping(value = "/update-profile")
    public ResponseEntity<ApiResponse> updateProfile(@Valid @RequestPart(value = "profileRequest", required = false) ProfileRequest profileRequest,
                                                     @RequestPart(value = "profileImage", required = false) MultipartFile profileImage) {
        Locale locale = LocaleContextHolder.getLocale();
        if(profileImage==null && profileRequest==null) {
            throw new InvalidResourceException("Nothing to update!");
        }
        if (profileImage != null && !isImageFile(profileImage)) {
            throw new InvalidResourceException(messageSource.getMessage("error.image.invalid.format", null, locale));
        }
        ProfileResponse data = userService.updateProfile(profileRequest, profileImage);
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.profile.success", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ROLE_SELLER', 'ROLE_CUSTOMER','ROLE_ADMIN')")
    @PatchMapping("/update-password")
    public ResponseEntity<SuccessResponse> updatePassword(@Valid @RequestBody ResetPasswordRequest resetPasswordRequest) {
        String message = userService.updatePassword(resetPasswordRequest.getPassword(), resetPasswordRequest.getConfirmPassword());
        SuccessResponse response = SuccessResponse.builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .build();
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ROLE_SELLER', 'ROLE_CUSTOMER')")
    @PutMapping("/update-address")
    public ResponseEntity<ApiResponse> updateAddress(@RequestParam(required = false) String id,
                                                     @Valid @RequestBody AddressRequest addressRequest) {
        AddressResponse data;
        if(addressRequest==null) {
            throw new InvalidResourceException("Nothing to update!");
        }
        if (id == null)
            data = userService.updateAddress(addressRequest);
        else
            data = userService.updateAddress(id, addressRequest);
        Locale locale = LocaleContextHolder.getLocale();
        ApiResponse response = ApiResponse.builder()
                .status(HttpStatus.OK.value())
                .message(messageSource.getMessage("message.add.address", null, locale))
                .data(data)
                .build();
        return ResponseEntity.ok(response);
    }

    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && (
                contentType.equals("image/png") ||
                        contentType.equals("image/jpg") ||
                        contentType.equals("image/jpeg") ||
                        contentType.equals("image/gif") ||
                        contentType.equals("image/bmp")
        );
    }

}
