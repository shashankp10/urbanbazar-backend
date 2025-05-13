package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.AddressCreateRequest;
import com.bootcamp.urbanbazaar.dto.request.AddressRequest;
import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.entity.user.Address;
import com.bootcamp.urbanbazaar.entity.user.Customer;
import com.bootcamp.urbanbazaar.exception.customException.*;
import com.bootcamp.urbanbazaar.repository.user.AddressRepo;
import com.bootcamp.urbanbazaar.repository.user.CustomerRepo;
import com.bootcamp.urbanbazaar.service.CustomerService;
import jakarta.mail.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepo customerRepo;
    private final ModelMapper modelMapper;
    private final AddressRepo addressRepo;
    private final MessageSource messageSource;

    @Override
    public Set<AddressResponse> viewAllAddresses() {
        Locale locale  = LocaleContextHolder.getLocale();
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.emailNotFound", null, locale)));
        log.info("Returned {} customer addresses!", customer.getAddresses().size());
        Set<Address> addresses = customer.getAddresses();
        Set<AddressResponse> response = new HashSet<>();
        for(Address address : addresses) {
            response.add(AddressResponse.builder()
                .id(address.getId())
                .addressLine(address.getAddressLine())
                .city(address.getCity())
                .state(address.getState())
                .country(address.getCountry())
                .label(address.getLabel())
                .zipcode(address.getZipcode())
                .isDefault(address.getIsDefault())
                .build());
        }
        return response;
    }

    @Override
    @Transactional
    public AddressResponse addNewAddress(AddressCreateRequest addressCreateRequest) {
        Locale locale  = LocaleContextHolder.getLocale();
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Customer customer = customerRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.notFound", null, locale)));

        if (customer.getAddresses() == null || customer.getAddresses().isEmpty()) {
            addressCreateRequest.setIsDefault(true); // First address should be default
            log.info("First address being added - setting as default");
        }
            // If the new address should be default, update any existing default address
        else if (addressCreateRequest.getIsDefault()) {
            log.info("Setting new address as default - updating existing default address");
            customer.getAddresses().stream()
                    .filter(address -> address.getIsDefault())
                    .findFirst()
                    .ifPresent(existingDefault -> {
                        existingDefault.setIsDefault(false);
                        addressRepo.save(existingDefault);
                        log.info("Previous default address updated");
                    });
        }

        Address newAddress = modelMapper.map(addressCreateRequest, Address.class);
        newAddress.setUser(customer);

        if (customer.getAddresses() == null) {
            customer.setAddresses(new HashSet<>());
        }
        customer.getAddresses().add(newAddress);
        Address savedAddress = addressRepo.save(newAddress);
        log.info("New address added to database with ID: {}", savedAddress.getId());
        return modelMapper.map(newAddress, AddressResponse.class);
    }

    @Override
    public String deleteAddress(String id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Locale locale  = LocaleContextHolder.getLocale();
        Address address = addressRepo.findAddressById(UUID.fromString(id))
                        .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.addressNotFound", null, locale)));
        if (address.getIsDefault())
           throw new InvalidResourceException(messageSource.getMessage("message.user.default.address", null, locale));

        if (!address.getCreatedBy().equals(email)) {
            throw new InvalidResourceException(messageSource.getMessage("error.address.unauthorized", null, locale));
        }

        addressRepo.delete(address);
        log.info("Address is deleted successfully!");
        return messageSource.getMessage("message.user.delete.address", null, locale);
    }

}
