package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.AddressRequest;
import com.bootcamp.urbanbazaar.dto.request.ProfileRequest;
import com.bootcamp.urbanbazaar.dto.response.AddressResponse;
import com.bootcamp.urbanbazaar.dto.response.ProfileResponse;
import com.bootcamp.urbanbazaar.entity.user.Address;
import com.bootcamp.urbanbazaar.entity.user.Customer;
import com.bootcamp.urbanbazaar.entity.user.Seller;
import com.bootcamp.urbanbazaar.entity.user.User;
import com.bootcamp.urbanbazaar.enums.UserRole;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.customException.InvalidTokenException;
import com.bootcamp.urbanbazaar.exception.customException.ResourceNotFoundException;
import com.bootcamp.urbanbazaar.jobs.EmailService;
import com.bootcamp.urbanbazaar.repository.user.AddressRepo;
import com.bootcamp.urbanbazaar.repository.user.CustomerRepo;
import com.bootcamp.urbanbazaar.repository.user.SellerRepo;
import com.bootcamp.urbanbazaar.repository.user.UserRepo;
import com.bootcamp.urbanbazaar.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepo userRepo;
    private final CustomerRepo customerRepo;
    private final SellerRepo sellerRepo;
    private final ModelMapper modelMapper;
    private final AddressRepo addressRepo;
    private final MessageSource messageSource;
    private final EmailService emailService;

    @Value("${base.image.url}")
    private String BASE_IMAGE_PATH;

    @Override
    public ProfileResponse viewProfile() {
        Locale locale = LocaleContextHolder.getLocale();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        log.info("Email is extracted from the security context");

        boolean isCustomer = auth.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals(UserRole.ROLE_CUSTOMER.name()));
        log.info("Role is extracted from the security context");

        if (isCustomer) {
            Customer customer = customerRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.notFound.customer", null, locale)));
            log.info("Customer profile fetched successfully for user ID: {}", customer.getId());

            ProfileResponse profileResponse = modelMapper.map(customer, ProfileResponse.class);

            String imageUrl = getImageUrlIfExists(customer.getId(), "users");
            log.info("Customer profile image : {}", imageUrl);
            if (imageUrl != null)
                profileResponse.setImageUrl(imageUrl);
            return profileResponse;
        } else {
            Seller seller = sellerRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.notFound.seller", null, locale)));

            log.info("Seller profile fetched successfully for user ID: {}", seller.getId());
            ProfileResponse profileResponse = modelMapper.map(seller, ProfileResponse.class);

            AddressResponse addressResponse = seller.getAddresses().stream()
                .filter(addr -> addr.getIsDefault() != null && addr.getIsDefault())
                .findFirst()
                .or(() -> seller.getAddresses().stream().findFirst())
                .map(address -> new AddressResponse(
                        address.getId(),
                        address.getCity(),
                        address.getState(),
                        address.getCountry(),
                        address.getAddressLine(),
                        address.getZipcode(),
                        address.getIsDefault(),
                        address.getLabel()))
                .orElse(null);

            profileResponse.setAddress(addressResponse);

            String imageUrl = getImageUrlIfExists(seller.getId(), "users");
            log.info("Customer profile image : {}", imageUrl);
            if (imageUrl != null)
                profileResponse.setImageUrl(imageUrl);
            return profileResponse;
        }
    }

    @Transactional
    @Override
    public ProfileResponse updateProfile(ProfileRequest profileRequest, MultipartFile profileImage) {
        Locale locale = LocaleContextHolder.getLocale();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        log.info("Email is extracted from the security context");

        boolean isCustomer = auth.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals(UserRole.ROLE_CUSTOMER.name()));
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals(UserRole.ROLE_ADMIN.name()));
        log.info("Role {} is extracted from the security context", UserRole.ROLE_CUSTOMER.name());

        ProfileResponse profileResponse = new ProfileResponse();
        if(isAdmin) {
            User admin = userRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.emailNotFound", null, locale)));

            if (profileRequest != null) {
                if (profileRequest.getFirstName() != null) admin.setFirstName(profileRequest.getFirstName());
                if (profileRequest.getMiddleName() != null) admin.setMiddleName(profileRequest.getMiddleName());
                if (profileRequest.getLastName() != null) admin.setLastName(profileRequest.getLastName());
            }
            User savedAdmin = userRepo.save(admin);

            if (profileImage != null && !profileImage.isEmpty()) {
                saveImage(profileImage, admin.getId(), "users");
                log.info("Profile image of customer is uploaded");
            }
            log.info("Customer profile stored successfully in the db");

            if (profileRequest != null) {
                profileResponse.setFirstName(savedAdmin.getFirstName());
                profileResponse.setMiddleName(savedAdmin.getMiddleName());
                profileResponse.setLastName(savedAdmin.getLastName());
            }

            String imageUrl = getImageUrlIfExists(admin.getId(), "users");
            log.info("Customer profile image : {}", imageUrl);
            if (profileImage != null && imageUrl != null)
                profileResponse.setImageUrl(imageUrl);
            return profileResponse;
        }else if (isCustomer) {
            Customer customer = customerRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.emailNotFound", null, locale)));

            if (profileRequest != null) {
                if (profileRequest.getFirstName() != null) customer.setFirstName(profileRequest.getFirstName());
                if (profileRequest.getMiddleName() != null) customer.setMiddleName(profileRequest.getMiddleName());
                if (profileRequest.getLastName() != null) customer.setLastName(profileRequest.getLastName());
                if (profileRequest.getContact() != null) customer.setContact(profileRequest.getContact());
            }
            Customer savedCustomer = customerRepo.save(customer);

            if (profileImage != null && !profileImage.isEmpty()) {
                saveImage(profileImage, customer.getId(), "users");
                log.info("Profile image of customer is uploaded");
            }
            log.info("Customer profile stored successfully in the db");

            if (profileRequest != null) {
                profileResponse.setFirstName(savedCustomer.getFirstName());
                profileResponse.setMiddleName(savedCustomer.getMiddleName());
                profileResponse.setLastName(savedCustomer.getLastName());
                profileResponse.setContact(savedCustomer.getContact());
            }

            String imageUrl = getImageUrlIfExists(customer.getId(), "users");
            log.info("Customer profile image : {}", imageUrl);
            if (profileImage != null && imageUrl != null)
                profileResponse.setImageUrl(imageUrl);
            return profileResponse;
        } else {
            Seller seller = sellerRepo.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.emailNotFound", null, locale)));
            if (profileRequest!=null && sellerRepo.existsByGst(profileRequest.getGst())) {
                throw new InvalidResourceException(messageSource.getMessage("message.user.gst", null, locale));
            }

            if (profileRequest!=null && sellerRepo.existsByCompanyName(profileRequest.getCompanyName())) {
                throw new InvalidResourceException(messageSource.getMessage("message.user.company", null, locale));
            }

            if(profileRequest!=null) {
                if (profileRequest.getFirstName() != null) seller.setFirstName(profileRequest.getFirstName());
                if (profileRequest.getMiddleName() != null) seller.setMiddleName(profileRequest.getMiddleName());
                if (profileRequest.getLastName() != null) seller.setLastName(profileRequest.getLastName());
                if (profileRequest.getCompanyContact() != null)
                    seller.setCompanyContact(profileRequest.getCompanyContact());
                if (profileRequest.getGst() != null) seller.setGst(profileRequest.getGst());
                if (profileRequest.getCompanyName() != null) seller.setCompanyName(profileRequest.getCompanyName());
            }

            Seller savedSeller = sellerRepo.save(seller);
            if (profileImage != null && !profileImage.isEmpty()) {
                saveImage(profileImage, seller.getId(), "users");
                log.info("Profile image of seller is uploaded");
            }
            log.info("Seller profile stored successfully in the db");
            profileResponse.setFirstName(savedSeller.getFirstName());
            profileResponse.setMiddleName(savedSeller.getMiddleName());
            profileResponse.setLastName(savedSeller.getLastName());
            profileResponse.setContact(savedSeller.getCompanyContact());
            profileResponse.setGst(savedSeller.getGst());
            profileResponse.setCompanyName(savedSeller.getCompanyName());

            String imageUrl = getImageUrlIfExists(seller.getId(), "users");
            log.info("Customer profile image : {}", imageUrl);
            if (profileImage != null && imageUrl != null)
                profileResponse.setImageUrl(imageUrl);
            return profileResponse;
        }

    }

    @Override
    public String updatePassword(String password, String confirmPassword) {
        Locale locale = LocaleContextHolder.getLocale();
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Email : {} is extracted from the security context", email);
        User user = userRepo.findByEmail(email).orElseThrow(
                () -> new ResourceNotFoundException("User not found!")
        );

        if((passwordEncoder.matches(password, user.getPassword()))){
            throw new InvalidResourceException("New password cannot be same as current password!");
        }

        if (password.matches(confirmPassword)) {
            userRepo.updatePassword(email, passwordEncoder.encode(password), LocalDateTime.now());
            log.info("Password is updated into the db!");
            emailService.sendPasswordResetConfirmationEmail(email);
            return messageSource.getMessage("message.user.password.success", null, locale);
        } else {
            throw new InvalidResourceException(messageSource.getMessage("message.user.invalidPassword", null, locale));
        }
    }

    @Transactional
    @Override
    public AddressResponse updateAddress(String id, AddressRequest addressRequest) {
        Locale locale = LocaleContextHolder.getLocale();
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Email : {} is extracted from the security context", email);
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.notFound", null, locale)));
        log.info("Customer object is fetched successfully!");
        Address address = user.getAddresses().stream()
                .filter(e -> e.getId().equals(UUID.fromString(id)))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.addressNotFound", null, locale)));
        log.info("Address fetched");

        // If this was default and client wants to unset default status
        if (addressRequest.getIsDefault() != null && address.getIsDefault() && !addressRequest.getIsDefault()) {
            // Check if there's another default address
            boolean hasOtherDefaultAddress = user.getAddresses().stream()
                    .anyMatch(a -> a.getIsDefault() && !a.getId().equals(UUID.fromString(id)));

            if (!hasOtherDefaultAddress) {
                throw new InvalidResourceException(messageSource.getMessage("message.user.address.requireDefault", null, locale));
            }
        }

        if (addressRequest.getIsDefault() != null && !address.getIsDefault() && addressRequest.getIsDefault()) {
            // Find the current default address and unset it
            user.getAddresses().stream()
                    .filter(a -> a.getIsDefault() && !a.getId().equals(UUID.fromString(id)))
                    .findFirst()
                    .ifPresent(defaultAddress -> {
                        defaultAddress.setIsDefault(false);
                        addressRepo.save(defaultAddress);
                        log.info("Previous default address updated");
                    });
        }
        if(addressRequest.getLabel() != null &&
                !Arrays.asList("HOME", "OFFICE").contains(addressRequest.getLabel().toUpperCase())) {
            throw new InvalidResourceException("Address label must be either 'HOME' or 'OFFICE'");
        }

        modelMapper.map(addressRequest, address);
        if(addressRequest.getLabel()!=null)
            address.setLabel(addressRequest.getLabel().toUpperCase());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isSeller = auth.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_SELLER"));
        if (isSeller) {
            address.setIsDefault(true);
        }
        Address savedAddress = addressRepo.save(address);
        log.info("Address has been updated in the database!");

        return modelMapper.map(savedAddress, AddressResponse.class);

    }

    @Override
    public AddressResponse updateAddress(AddressRequest addressRequest) {
        // Seller
        Locale locale = LocaleContextHolder.getLocale();
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Email : {} is extracted from the security context", email);
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.notFound", null, locale)));
        log.info("User object is fetched successfully!");
        Address address = user.getAddresses().stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.addressNotFound", null, locale)));
        log.info("Address fetched");
        modelMapper.map(addressRequest, address);
        address.setIsDefault(true);  // if client tries to set default as false
        addressRepo.save(address);
        log.info("Address has been updated in the database!");
        return modelMapper.map(address, AddressResponse.class);
    }

    private String getImageUrlIfExists(Long userId, String folderName) {
        File dir = new File(BASE_IMAGE_PATH + File.separator + folderName);
        if (dir.exists() && dir.isDirectory()) {
            File[] matchingFiles = dir.listFiles(file -> file.getName().startsWith(userId.toString()));
            if (matchingFiles != null && matchingFiles.length > 0) {
                return String.format(
                        "http://%s:8080/api/images/%s/%s",
                        getIP(),
                        folderName,
                        matchingFiles[0].getName()
                );

            }
        }
        return null;
    }

    public String getIP() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("google.com", 80));
            log.debug("Current IP address {}", socket.getLocalAddress().getHostAddress());
            return socket.getLocalAddress().getHostAddress();
        } catch (IOException ex) {
            log.error("Unable to find the IP address!");
            return "localhost";
        }
    }

    private void saveImage(MultipartFile profileImage, Long userId, String type) {
        Locale locale = LocaleContextHolder.getLocale();
        try {
            // Create the directory if it doesn't exist
            File directory = new File(BASE_IMAGE_PATH + File.separator + type);
            if (!directory.exists()) {
                directory.mkdirs();
                log.info("Created directory: " + directory.getAbsolutePath());
            }

            // Get the file extension
            String originalFilename = profileImage.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // Create the file path with user ID as the filename
            String filePath = BASE_IMAGE_PATH + File.separator + type + File.separator + userId + fileExtension;

            // Save the file
            File dest = new File(filePath);
            profileImage.transferTo(dest);

            log.info("Profile image saved successfully at: " + filePath);
        } catch (IOException e) {
            log.error("Error saving profile image", e);
            throw new RuntimeException(messageSource.getMessage("message.user.failed.save.profile", null, locale));
        }
    }
}
