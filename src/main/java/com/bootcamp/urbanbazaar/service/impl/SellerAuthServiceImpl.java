package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.AddressRequest;
import com.bootcamp.urbanbazaar.dto.request.SellerRegistrationRequest;
import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.dto.response.SellerRegistrationResponse;
import com.bootcamp.urbanbazaar.dto.response.SellerResponse;
import com.bootcamp.urbanbazaar.entity.user.Address;
import com.bootcamp.urbanbazaar.entity.user.Roles;
import com.bootcamp.urbanbazaar.entity.user.Seller;
import com.bootcamp.urbanbazaar.enums.UserRole;
import com.bootcamp.urbanbazaar.exception.customException.*;
import com.bootcamp.urbanbazaar.repository.user.AddressRepo;
import com.bootcamp.urbanbazaar.repository.user.RoleRepo;
import com.bootcamp.urbanbazaar.repository.user.SellerRepo;
import com.bootcamp.urbanbazaar.repository.user.UserRepo;
import com.bootcamp.urbanbazaar.jobs.EmailService;
import com.bootcamp.urbanbazaar.service.SellerAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class SellerAuthServiceImpl implements SellerAuthService {

    private final PasswordEncoder passwordEncoder;
    private final SellerRepo sellerRepo;
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final EmailService emailService;
    private final ModelMapper modelMapper;
    private final AddressRepo addressRepo;
    private final MessageSource messageSource;

    @Override
    @Transactional
    public SellerRegistrationResponse sellerRegister(SellerRegistrationRequest request) {
        Locale locale  = LocaleContextHolder.getLocale();
        if (userRepo.existsByEmail(request.getEmail())) {
            throw new InvalidResourceException(messageSource.getMessage("message.user.alreadyExists", null, locale));
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new InvalidResourceException(messageSource.getMessage("message.user.password.mismatch", null, locale));
        }

        if(sellerRepo.existsByGst(request.getGst())) {
            throw new InvalidResourceException(messageSource.getMessage("message.user.gst", null, locale));
        }

        if(sellerRepo.existsByCompanyName(request.getCompanyName())) {
            throw new InvalidResourceException(messageSource.getMessage("message.user.company", null, locale));
        }

        String label = request.getCompanyAddress().getLabel();
        if(label != null &&
                !Arrays.asList("HOME", "OFFICE").contains(label.toUpperCase())) {
            throw new InvalidResourceException("Address label must be either 'HOME' or 'OFFICE'");
        }
        Seller seller = modelMapper.map(request, Seller.class);
        seller.setPassword(passwordEncoder.encode(request.getPassword()));
        seller.setCompanyName(request.getCompanyName().toLowerCase());
        seller.setPasswordUpdateDate(LocalDateTime.now());
        Roles userRole = roleRepo.findByAuthority(UserRole.ROLE_SELLER.name())
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.role.not.found", null, locale)));
        seller.setRole(userRole);
        Seller savedSeller = sellerRepo.save(seller);

        Address address = modelMapper.map(request.getCompanyAddress(), Address.class);
        address.setUser(savedSeller);
        address.setIsDefault(true);
        address.setLabel(request.getCompanyAddress().getLabel().toUpperCase());
        Address savedAddress = addressRepo.save(address);
        log.info("Seller is registered successfully!");

        emailService.sendAccountRegisteredConfirmationMailToSeller(savedSeller);
        log.info("Registration email is sent to the new seller");

        SellerRegistrationResponse response = modelMapper.map(savedSeller, SellerRegistrationResponse.class);
        response.setCompanyAddress(modelMapper.map(savedAddress, AddressResponse.class));
        return response;
    }

}
