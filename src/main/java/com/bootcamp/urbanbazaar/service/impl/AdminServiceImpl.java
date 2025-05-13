package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.dto.response.CustomerResponse;
import com.bootcamp.urbanbazaar.dto.response.SellerResponse;
import com.bootcamp.urbanbazaar.entity.user.Customer;
import com.bootcamp.urbanbazaar.entity.user.Seller;
import com.bootcamp.urbanbazaar.entity.user.Token;
import com.bootcamp.urbanbazaar.entity.user.User;
import com.bootcamp.urbanbazaar.enums.TokenType;
import com.bootcamp.urbanbazaar.enums.UserRole;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.customException.InvalidTokenException;
import com.bootcamp.urbanbazaar.exception.customException.ResourceNotFoundException;
import com.bootcamp.urbanbazaar.repository.user.CustomerRepo;
import com.bootcamp.urbanbazaar.repository.user.SellerRepo;
import com.bootcamp.urbanbazaar.repository.user.TokenRepo;
import com.bootcamp.urbanbazaar.repository.user.UserRepo;
import com.bootcamp.urbanbazaar.service.AdminService;
import com.bootcamp.urbanbazaar.jobs.EmailService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final CustomerRepo customerRepo;
    private final SellerRepo sellerRepo;
    private final UserRepo userRepo;
    private final EmailService emailService;
    private final MessageSource messageSource;
    private final TokenRepo tokenRepo;

    @Override
    public List<CustomerResponse> getAllCustomers(Integer pageNo, Integer pageSize, String sortBy, String email) {
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(sortBy).ascending());  // by default ascending order sorting
        Page<Customer> pageRequest;
        if(email!=null && !email.isBlank()) {
            pageRequest = customerRepo.findByEmailContaining(email.trim(), pageable);
        } else {
            pageRequest = customerRepo.findAll(pageable);
        }

        List<CustomerResponse> customerResponseList = new ArrayList<>();
        pageRequest.stream().forEach(e ->
                customerResponseList.add(CustomerResponse.builder()
                .id(e.getId())
                .email(e.getEmail())
                .fullName(e.getFirstName() + " " + (e.getMiddleName()==null ? "" : e.getMiddleName()) + " " + e.getLastName())
                .isActive(e.getIsActive())
                .build())
        );
        log.info("Returning {} customer responses", customerResponseList.size());
        return customerResponseList;
    }

    @Override
    public List<SellerResponse> getAllSeller(Integer pageNo, Integer pageSize, String sortBy, String email) {
        Locale locale  = LocaleContextHolder.getLocale();
        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(sortBy).ascending());
        Page<Seller> pageRequest;
        if(email!=null && !email.isBlank()) {
            pageRequest = sellerRepo.findByEmailContaining(email, pageable);
        } else {
            pageRequest = sellerRepo.findAll(pageable);
        }
        List<SellerResponse> sellerResponseList = new ArrayList<>();


        for (Seller seller : pageRequest.getContent()) {
            SellerResponse.SellerResponseBuilder sellerResponseBuilder = SellerResponse.builder()
                .id(seller.getId())
                .email(seller.getEmail())
                .fullName(seller.getFirstName() + " " +
                    (seller.getMiddleName() == null ? "" : seller.getMiddleName() + " ") +
                    seller.getLastName())
                .isActive(seller.getIsActive())
                .companyName(seller.getCompanyName())
                .companyContact(seller.getCompanyContact());

            AddressResponse addressResponse = seller.getAddresses().stream().findFirst()
                .map(address -> new AddressResponse(
                    address.getId(),
                    address.getCity(),
                    address.getState(),
                    address.getCountry(),
                    address.getAddressLine(),
                    address.getZipcode(),
                    address.getIsDefault(),
                    address.getLabel()))
                .orElseThrow(() -> new ResourceNotFoundException(
                    messageSource.getMessage("message.user.addressNotFound", null, locale)
                ));

            sellerResponseList.add(sellerResponseBuilder
                    .companyAddress(addressResponse)
                    .build());
        }

        log.info("Returning {} seller responses", sellerResponseList.size());
        return sellerResponseList;
    }

    @Override
    public String updateActivateStatus(@NotNull Long id, Boolean isActive) {
        Locale locale  = LocaleContextHolder.getLocale();
        if(id==1)
            throw new InvalidResourceException("Activation status of admin cannot be changed!");
        userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.notFound",null,locale)));
        String userEmail = userRepo.findEmailById(id)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.emailNotFound", null, locale)));
        boolean isAlreadyActive = userRepo.findIsActiveById(id)
                .orElseThrow(() -> new InvalidResourceException(messageSource.getMessage("message.user.alreadyActive", null, locale)));
        
        if(isActive) {
            if(isAlreadyActive) {
                log.info("User account is already active.");
                return messageSource.getMessage("message.user.alreadyActive", null, locale);
            }
            userRepo.updateActiveStatus(id, true);
            emailService.sendAccountActivationConfirmationEmail(userEmail);
            log.info("User account is activated!");
            return messageSource.getMessage("message.user.account.activate", null, locale);
        } else {
            if(!isAlreadyActive) {
                log.info("User account is already deactivated!");
                return  messageSource.getMessage("message.user.already.deactivate", null, locale);
            }
            userRepo.updateActiveStatus(id, false);

            // Blacklist all the refresh and access token associated with the user
            List<Token> accessTokenList = tokenRepo.findAllByEmailAndTokenType(userEmail, TokenType.ACCESS_TOKEN)
                    .orElse(Collections.emptyList());
            List<Token> refreshTokenList = tokenRepo.findAllByEmailAndTokenType(userEmail, TokenType.REFRESH_TOKEN)
                    .orElse(Collections.emptyList());

            accessTokenList.forEach(accessToken -> accessToken.setBlacklisted(true));
            refreshTokenList.forEach(refreshToken -> refreshToken.setBlacklisted(true));

            tokenRepo.saveAll(accessTokenList);
            tokenRepo.saveAll(refreshTokenList);
            emailService.sendAccountDeActivationEmail(userEmail);
            log.info("User account is deactivated.");
            return  messageSource.getMessage("message.user.deactivate", null, locale);
        }

    }

}
