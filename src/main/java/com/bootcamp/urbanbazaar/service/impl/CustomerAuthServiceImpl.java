package com.bootcamp.urbanbazaar.service.impl;

import com.bootcamp.urbanbazaar.dto.request.LoginRequest;
import com.bootcamp.urbanbazaar.dto.request.CustomerRegistrationRequest;
import com.bootcamp.urbanbazaar.dto.response.CustomerRegistrationResponse;
import com.bootcamp.urbanbazaar.dto.response.LoginResponse;
import com.bootcamp.urbanbazaar.dto.response.LogoutResponse;
import com.bootcamp.urbanbazaar.dto.response.RefreshTokenResponse;
import com.bootcamp.urbanbazaar.entity.user.Customer;
import com.bootcamp.urbanbazaar.entity.user.Roles;
import com.bootcamp.urbanbazaar.entity.user.Token;
import com.bootcamp.urbanbazaar.entity.user.User;
import com.bootcamp.urbanbazaar.enums.TokenDuration;
import com.bootcamp.urbanbazaar.enums.TokenType;
import com.bootcamp.urbanbazaar.enums.UserRole;
import com.bootcamp.urbanbazaar.exception.customException.*;
import com.bootcamp.urbanbazaar.repository.user.CustomerRepo;
import com.bootcamp.urbanbazaar.repository.user.RoleRepo;
import com.bootcamp.urbanbazaar.repository.user.TokenRepo;
import com.bootcamp.urbanbazaar.repository.user.UserRepo;
import com.bootcamp.urbanbazaar.security.CustomUserDetails;
import com.bootcamp.urbanbazaar.security.JwtService;
import com.bootcamp.urbanbazaar.security.CustomUserDetailsService;
import com.bootcamp.urbanbazaar.service.CustomerAuthService;
import com.bootcamp.urbanbazaar.jobs.EmailService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerAuthServiceImpl implements CustomerAuthService {

    private final CustomerRepo customerRepo;
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService userService;
    private final TokenRepo tokenRepo;
    private final CustomUserDetails userServiceImpl;
    private final ModelMapper modelMapper;
    private final AuthenticationManager authenticationManager;

    private final MessageSource messageSource;

    @Value("${password.expire.day}")
    private Long passwordExpirationDays;

    @Override
    @Transactional
    public CustomerRegistrationResponse registerCustomer(CustomerRegistrationRequest request) {
        Locale locale  = LocaleContextHolder.getLocale();
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            log.warn("User password doesn't match with confirm password!");
            throw new InvalidResourceException(messageSource.getMessage("message.user.invalidPassword", null, locale));
        }

        if (userRepo.existsByEmail(request.getEmail())) {
            log.warn("User email already exists!");
            throw new ResourceAlreadyExistsException(messageSource.getMessage("message.user.alreadyExists", null, locale));
        }


        Customer customer = modelMapper.map(request, Customer.class);
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setPasswordUpdateDate(LocalDateTime.now());

        // TODO : write this elegantly
        Roles userRole = roleRepo.findByAuthority(UserRole.ROLE_CUSTOMER.name()).get();
        customer.setRole(userRole);


        String activationToken = jwtService.generateToken(request.getEmail(), TokenDuration.ACTIVATION_TOKEN.getDurationMinutes(), TokenType.ACTIVATION_TOKEN);
        log.debug("Activation token is generated!");

        storeTokenInDB(request.getEmail(), activationToken, TokenType.ACTIVATION_TOKEN, null);
        log.debug("Activation token is  stored into the db!");

        Customer savedCustomer = customerRepo.save(customer);
        log.debug("User is successfully registered as customer!");

        emailService.sendAccountActivationEmail(savedCustomer.getEmail(), activationToken);
        log.info("Account activation email sent to user!");

        return CustomerRegistrationResponse
                .builder()
                .firstName(request.getFirstName())
                .middleName(request.getMiddleName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .contact(request.getContact())
                .build();
    }

    @Override
    public String activateCustomer(String token) {
        Locale locale  = LocaleContextHolder.getLocale();
        try {
            String userEmail = jwtService.extractUserName(token);

            Token activationToken = tokenRepo.findByEmailAndTokenType(userEmail, TokenType.ACTIVATION_TOKEN)
                    .orElseThrow(() -> new InvalidTokenException(messageSource.getMessage("message.user.tokenNotFound", null, locale)));

            String dbToken = activationToken.getTokenValue();
            String tokenType = jwtService.extractTokenType(token);
            if (!dbToken.equals(token) || !tokenType.equals(TokenType.ACTIVATION_TOKEN.toString())) {
                throw new InvalidTokenException(messageSource.getMessage("message.user.invalidToken", null, locale));
            }

            User user = userRepo.findByEmail(userEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User email not found"));
            if(user.getIsActive()) {
                throw new ResourceAlreadyExistsException(messageSource.getMessage("message.user.alreadyExists", null, locale));
            }

            if(user.getIsLocked()) {
                throw new AccountLockedException(messageSource.getMessage("message.user.locked", null, locale));
            }

            user.setIsActive(true);
            userRepo.save(user);
            log.info("User status is set to active!");

            tokenRepo.deleteToken(userEmail, TokenType.ACTIVATION_TOKEN);
            log.info("Activation token is deleted after account activation!");

            emailService.sendAccountActivationConfirmationEmail(user.getEmail());
            log.info("Account activation confirmation mail is sent to user!");
            return messageSource.getMessage("message.user.account.activate", null, locale);

        } catch (ExpiredJwtException ex) {
            String email = ex.getClaims().getSubject();
            tokenRepo.deleteToken(email, TokenType.ACTIVATION_TOKEN);
            log.info("Activation token is deleted as it's expired!");
            if (email != null) {
                String activationToken = jwtService.generateToken(email, TokenDuration.ACTIVATION_TOKEN.getDurationMinutes(), TokenType.ACTIVATION_TOKEN);
                log.info("Activation token is generated!");

                storeTokenInDB(email, activationToken, TokenType.ACTIVATION_TOKEN, null);
                log.info("Activation token is  stored into the db!");

                emailService.sendAccountActivationEmail(email, activationToken);
                log.info("Used token is expired, sent new activation token to user!");

                return messageSource.getMessage("message.user.expiredToken", null, locale);
            } else {
                log.error("Unable to extract email from token!");
                throw new ResourceNotFoundException(messageSource.getMessage("message.user.unableToExtractToken", null, locale));
            }
        } catch (ResourceNotFoundException | InvalidResourceException | SignatureException ex) {
            throw new InvalidTokenException(messageSource.getMessage("message.user.invalidToken", null, locale));
        } catch (ResourceAlreadyExistsException ex) {
            throw new ResourceAlreadyExistsException(ex.getMessage());
        } catch (AccountLockedException  ex) {
            throw new AccountLockedException(ex.getMessage());
        } catch  (RuntimeException ex) {
            throw new RuntimeException(messageSource.getMessage("message.internal.serverError", null, locale));
        }

    }

    @Override
    public String reactivateCustomer(String email) {
        Locale locale  = LocaleContextHolder.getLocale();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(messageSource.getMessage("message.user.emailNotFound", null, locale)));
        if(!user.getEmail().equals(email)) {
            throw new InvalidResourceException(messageSource.getMessage("message.user.invalidEmail", null, locale)
            );
        }
        if(user.getIsActive()) {
            throw new ResourceAlreadyExistsException(messageSource.getMessage("message.user.alreadyActive", null, locale)
            );
        }
        if(user.getIsLocked()) {
            throw new AccountLockedException(messageSource.getMessage("message.user.locked", null, locale)
            );
        }

        // if user sends multiple request for activation-token, delete the previously generate token
        tokenRepo.findByEmailAndTokenType(email, TokenType.ACTIVATION_TOKEN)
                .ifPresent(token -> tokenRepo.deleteToken(email, TokenType.ACTIVATION_TOKEN));
        log.info("Deleted the previously existing activation token!");

        String activationToken = jwtService.generateToken(email, TokenDuration.ACTIVATION_TOKEN.getDurationMinutes(), TokenType.ACTIVATION_TOKEN);
        log.info("Activation token is generated!");

        storeTokenInDB(email, activationToken, TokenType.ACTIVATION_TOKEN, null);
        log.info("Activation token is  stored into the db!");

        emailService.sendAccountActivationEmail(email, activationToken);
        log.info("Activation token sent to user's email for account reactivation!");

        return messageSource.getMessage("message.user.activationEmail", null, locale);
    }

    @Override
    public String forgotPassword(String email) {
        Locale locale  = LocaleContextHolder.getLocale();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.notFound", null, locale)));
        if(!user.getEmail().equals(email)) {
            throw new InvalidResourceException(messageSource.getMessage("message.user.invalidEmail", null, locale));
        }
        if(!user.getIsActive()) {
            throw new ResourceAlreadyExistsException(messageSource.getMessage("message.user.notActive", null, locale));
        }

        if(user.getIsLocked()) {
            throw new AccountLockedException(messageSource.getMessage("message.user.locked", null, locale));
        }

        if(user.getIsDeleted()) {
            throw new ResourceNotFoundException("User is deleted");
        }

        //  if user sends multiple request for forgot-password, delete the previously generate token
        tokenRepo.findByEmailAndTokenType(email, TokenType.RESET_PASSWORD_TOKEN)
                .ifPresent(token -> tokenRepo.deleteToken(email, TokenType.RESET_PASSWORD_TOKEN));
        log.info("Deleted the previously existing forgot password token!");

        String resetToken = jwtService.generateToken(email, TokenDuration.RESET_PASSWORD_TOKEN.getDurationMinutes(), TokenType.RESET_PASSWORD_TOKEN);
        log.info("Forgot password token is generated!");

        storeTokenInDB(email, resetToken, TokenType.RESET_PASSWORD_TOKEN, null);
        log.info("Forgot password token is stored into the db!");

        emailService.sendForgotPasswordEmail(email, resetToken);
        log.info("Forgot password token sent to user's email!");

        return messageSource.getMessage("message.user.resetPassword.email", null, locale);
    }

    @Override
    public String resetPassword(String token, String password, String confirmPassword) {
        Locale locale  = LocaleContextHolder.getLocale();
        try {
            String email = jwtService.extractUserName(token);
            String tokenType = jwtService.extractTokenType(token);

            if(!tokenType.equals(TokenType.RESET_PASSWORD_TOKEN.toString()))
                throw new InvalidTokenException(messageSource.getMessage("message.user.invalidToken", null, locale));

            User user = userRepo.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException(messageSource.getMessage("message.user.notFound", null, locale)));
            if(!user.getIsActive()) {
                throw new ResourceAlreadyExistsException(messageSource.getMessage("message.user.notActive", null, locale));
            }

            if(user.getIsLocked()) {
                throw new AccountLockedException(messageSource.getMessage("message.user.locked", null, locale));
            }

            if(user.getIsDeleted()) {
                throw new ResourceNotFoundException("User is deleted");
            }
            Token resetPasswordToken = tokenRepo.findByEmailAndTokenType(email, TokenType.RESET_PASSWORD_TOKEN)
                    .orElseThrow(() -> new InvalidTokenException(messageSource.getMessage("message.user.tokenNotFound", null, locale)
                    ));
            String resetPasswordTokenFromDB = resetPasswordToken.getTokenValue();
            if(!token.equals(resetPasswordTokenFromDB)) {
                log.warn("Provided forgot-password token doesn't match with the stored token!");
                throw new InvalidTokenException(messageSource.getMessage("message.user.invalidToken", null, locale)
                );
            }

            if(!password.equals(confirmPassword))
                throw new BadCredentialsException(messageSource.getMessage("message.user.invalidPassword", null, locale)
                );

            if(passwordEncoder.matches(password, user.getPassword())) {
                throw new BadCredentialsException(messageSource.getMessage("message.user.passwordCannotBeSame", null, locale)
                );
            }

            userRepo.updatePassword(email, passwordEncoder.encode(password), LocalDateTime.now());
            log.info("User password is updated successfully!");

            emailService.sendPasswordResetConfirmationEmail(email);
            log.info("Confirmation mail for password-update is sent to user");

            tokenRepo.deleteToken(email, TokenType.RESET_PASSWORD_TOKEN);
            log.info("Deleted the stored forgot password token from the database!");

            // Blacklist all the refresh and access token associated with the user
            List<Token> accessTokenList = tokenRepo.findAllByEmailAndTokenType(email, TokenType.ACCESS_TOKEN)
                    .orElse(Collections.emptyList());
            List<Token> refreshTokenList = tokenRepo.findAllByEmailAndTokenType(email, TokenType.REFRESH_TOKEN)
                    .orElse(Collections.emptyList());

            accessTokenList.forEach(accessToken -> accessToken.setBlacklisted(true));
            refreshTokenList.forEach(refreshToken -> refreshToken.setBlacklisted(true));

            tokenRepo.saveAll(accessTokenList);
            tokenRepo.saveAll(refreshTokenList);

            return messageSource.getMessage("message.user.passwordUpdate", null, locale);

        } catch (ExpiredJwtException ex) {
            tokenRepo.deleteToken(ex.getClaims().getSubject(), TokenType.RESET_PASSWORD_TOKEN);
            log.info("Deleted the expired forgot password token from the database!");
            throw new InvalidTokenException(messageSource.getMessage("message.user.tokenExpired", null, locale));
        } catch(SignatureException ex) {
            throw new SignatureException(messageSource.getMessage("message.user.invalidToken", null, locale));
        }
    }

    /**
     *  TODO : update the comment
     *  1. The user is authenticated using the loginRequest via the authentication manager.
     *  2. If authentication is successful, the authentication object is added to the security context.
     *  3. Access and refresh tokens are generated. A unique tokenPairId is created to map the access token
     *     with its corresponding refresh token for secure storage.
     *
     * @param loginRequest [email, password]
     * @return loginResponse [access_token, refresh_token]
     */

    @Override
    public LoginResponse userLogin(LoginRequest loginRequest) {
        Locale locale  = LocaleContextHolder.getLocale();
        try {
            if(isPasswordExpired(loginRequest.getEmail())) {
                throw new InvalidResourceException(messageSource.getMessage("message.user.passwordExpired", null, locale)
                );
            }
            // Note : all the validation related to isActive, isLocked is done using userDetails
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),loginRequest.getPassword())
            );
            log.info("User is authenticated successfully!");

            String accessToken = jwtService.generateToken(
                    loginRequest.getEmail(),
                    TokenDuration.ACCESS_TOKEN.getDurationMinutes(),
                    TokenType.ACCESS_TOKEN
            );
            log.info("Access token generated successfully!");

            String refreshToken = jwtService.generateToken(
                    loginRequest.getEmail(),
                    TokenDuration.REFRESH_TOKEN.getDurationMinutes(),
                    TokenType.REFRESH_TOKEN
            );
            log.info("Refresh token generated successfully!");

            UUID tokenPairId = UUID.randomUUID();
            storeTokenInDB(loginRequest.getEmail(), accessToken, TokenType.ACCESS_TOKEN, tokenPairId);
            log.info("Access token stored in the database successfully!");

            storeTokenInDB(loginRequest.getEmail(), refreshToken, TokenType.REFRESH_TOKEN, tokenPairId);
            log.info("Refresh token stored in the database successfully!");

            // If user gets the password correct in less than 3 attempts!
            User user = userRepo.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found!"));
            if(user.getIsDeleted()) {
                throw new ResourceNotFoundException("User is deleted");
            }
            if(user.getInvalidAttemptCount() > 0) {
                user.setInvalidAttemptCount(0);
                userRepo.save(user);
                log.info("Invalid attempt count is set to 0");
            }

            log.info("User is logged in successfully!");
            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();
        } catch (LockedException e) {
            throw new LockedException(messageSource.getMessage("message.user.locked", null, locale));
        } catch (DisabledException e) {
            throw new DisabledException(messageSource.getMessage("message.user.notActive", null, locale));
        } catch (UsernameNotFoundException e){
            throw new UsernameNotFoundException(messageSource.getMessage("message.user.notFound", null, locale));
        } catch (BadCredentialsException e) {
            User user = userRepo.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException(messageSource.getMessage("message.user.notFound", null, locale)));

            if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                int invalidCount = user.getInvalidAttemptCount() + 1;
                user.setInvalidAttemptCount(invalidCount);
                userRepo.save(user);
                log.warn("Invalid password count is incremented to {} and store in db", invalidCount);
                if (user.getInvalidAttemptCount() >= 3) {
                    user.setIsLocked(true);
                    user.setIsActive(false);
                    user.setInvalidAttemptCount(0);
                    userRepo.save(user);
                    log.warn("User account is locked, because 3 successive invalid attempts!");

                    emailService.sendAccountBlockedEmail(loginRequest.getEmail());
                    log.info("Email is sent to notify the user that account is locked!");
                    throw new AccountLockedException(messageSource.getMessage("message.user.exceededLimit", null, locale));
                } else {
                    int remainingAttempts = 3 - invalidCount;
                    String errorMessage = messageSource.getMessage("message.user.bad.credentials", new Object[]{remainingAttempts}, locale);
                    throw new BadCredentialsException(errorMessage);
                }

            }
            throw new BadCredentialsException(messageSource.getMessage("message.user.invalidCredentials", null, locale));
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException(messageSource.getMessage("message.user.invalidCredentials", null, locale));
        }
    }

    /**
     *  TODO : update the comment
     *  1. Using refreshToken and tokenType, I will extract the unique tokenPairId
     *  2. Using tokenPairId I will extract the pair of tokens(access_token, refresh_token)
     *  3. Validate if refreshToken matched the stored refreshToken
     *  4. Blacklisted the accessToken previously stored for scheduler for cleanup
     *  5. If refresh_token is not expired issue new access_token, store and return
     *  6. else generate both tokens, store and return
     *
     * @param refreshToken
     * @return loginResponse [access_token, refresh_token]
     */
    @Transactional
    @Override
    public RefreshTokenResponse refreshToken(String refreshToken) {
        Locale locale  = LocaleContextHolder.getLocale();

        UUID tokenPairId = tokenRepo.findTokenPairIdByTokenValueAndTokenType(refreshToken, TokenType.REFRESH_TOKEN)
                .orElseThrow(() -> new InvalidTokenException(messageSource.getMessage("message.user.invalidToken", null, locale)));

        // Extract both tokens using pairId
        List<Token> tokenList = tokenRepo.findByTokenPairId(tokenPairId)
                .orElseThrow(() -> new InvalidTokenException(messageSource.getMessage("message.user.tokenNotFound", null, locale)));
        log.debug("Tokens are extracted using pairId");
        String storedRefreshToken = null;
        Token storedAccessToken = null;

        for (Token token : tokenList) {
            if (token.getTokenType().equals(TokenType.ACCESS_TOKEN) && !token.isBlacklisted()) {
                storedAccessToken = token;
            } else if (token.getTokenType().equals(TokenType.REFRESH_TOKEN) && !token.isBlacklisted()) {
                storedRefreshToken = token.getTokenValue();
            }
        }

        String tokenType;
        try {
             tokenType = jwtService.extractTokenType(refreshToken);
        } catch (ExpiredJwtException ex) {
            throw new ExpiredJwtException(null, null, messageSource.getMessage("message.user.expiredToken.logout", null, locale));
        }


        // check if stored refresh token and provide token are same
        if (!tokenType.equals(TokenType.REFRESH_TOKEN.toString())
                    ||  !refreshToken.equals(storedRefreshToken)) {
            throw new InvalidTokenException(messageSource.getMessage("message.user.invalidToken", null, locale));
        }

        try {
            String userEmail = jwtService.extractUserName(refreshToken);
            UserDetails userDetails = userService.loadUserByUsername(userEmail);
            jwtService.validateToken(refreshToken, userDetails);
            log.info("Refresh token is valid!");

            // Step 1 : Blacklist the old access token
            if (storedAccessToken != null) {
                storedAccessToken.setBlacklisted(true);
                tokenRepo.save(storedAccessToken);
                log.info("Blacklisted the old access token and update the db!");
            }
            // Step 2 : Generate new access token
            String newAccessToken = jwtService.generateToken(userEmail, TokenDuration.ACCESS_TOKEN.getDurationMinutes(), TokenType.ACCESS_TOKEN);
            log.info("Generated new access token!");

            // Step 3 : Save in db
            Token newAccessTokenEntity = Token.builder()
                    .email(userEmail)
                    .tokenValue(newAccessToken)
                    .tokenType(TokenType.ACCESS_TOKEN)
                    .tokenPairId(tokenPairId)
                    .build();
            tokenRepo.save(newAccessTokenEntity);
            log.info("New access token stored in db");

            return RefreshTokenResponse.builder()
                    .accessToken(newAccessToken)
                    .build();
        } catch (ExpiredJwtException e) {
            /*
            log.info("Refresh token has expired!");
            String userEmail = e.getClaims().getSubject();

            // Check if token exist before trying to blacklist them
            if (accessTokenEntity != null) {
                accessTokenEntity.setBlacklisted(true);
                tokenRepo.save(accessTokenEntity);
                log.info("Blacklisted the expired access token!");
            }

            if (refreshTokenEntity != null) {
                refreshTokenEntity.setBlacklisted(true);
                tokenRepo.save(refreshTokenEntity);
                log.info("Blacklisted the expired refresh token!");
            }

            // Generate new token pair
            UUID newTokenPairId = UUID.randomUUID();
            String newAccessToken = jwtService.generateToken(userEmail, TokenDuration.ACCESS_TOKEN.getDurationMinutes(), TokenType.ACCESS_TOKEN);
            log.info("Generated new access token!");
            String newRefreshToken = jwtService.generateToken(userEmail, TokenDuration.REFRESH_TOKEN.getDurationMinutes(), TokenType.REFRESH_TOKEN);
            log.info("Generated new refresh token!");

            // Store new tokens in database
            storeTokenInDB(userEmail, newAccessToken, TokenType.ACCESS_TOKEN, newTokenPairId);
            log.info("Stored new access token in the db!");

            storeTokenInDB(userEmail, newRefreshToken, TokenType.REFRESH_TOKEN, newTokenPairId);
            log.info("Stored new refresh token in the db!");
            return LoginResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .build();

             */
            throw new ExpiredJwtException(null, null, messageSource.getMessage("message.user.expiredToken.logout", null, locale));
        } catch (SignatureException | MalformedJwtException | InvalidResourceException ex) {
            throw new InvalidTokenException(messageSource.getMessage("message.user.invalidToken", null, locale));
        } catch (RuntimeException ex) {
            throw new RuntimeException(messageSource.getMessage("message.internal.serverError", null, locale));
        }

    }

    /**
     * TODO : update the comment
     *  1. Extract accessToken from HttpServletRequest
     *  2. Extract tokenPairId using accessToken and tokenType
     *  3. Blacklist both access_token and refresh_token
     *
     * @param request
     * @return LogoutResponse [message]
     */
    @Override
    public LogoutResponse userLogout(HttpServletRequest request) {
        Locale locale  = LocaleContextHolder.getLocale();
        String authHeader = request.getHeader("Authorization");
        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
            log.info("Extracted token from the header!");
        } else {
            throw new InvalidResourceException(messageSource.getMessage("message.internal.serverError", null, locale));
        }

        UUID tokenPairId = tokenRepo.findTokenPairIdByTokenValueAndTokenType(accessToken, TokenType.ACCESS_TOKEN)
                .orElseThrow(() -> new InvalidResourceException(messageSource.getMessage("message.internal.serverError", null, locale)));

        // Blacklist both tokens
        List<Token> tokenList = tokenRepo.findByTokenPairId(tokenPairId)
                .orElseThrow(() -> new InvalidTokenException(messageSource.getMessage("message.user.tokenNotFound", null, locale)));
        for (Token token : tokenList) {
            token.setBlacklisted(true);
            log.info("Blacklisted the token");
        }
        tokenRepo.saveAll(tokenList);
        log.info("Updated token status into the database and logged out the user!");
        return LogoutResponse.builder()
                .message(messageSource.getMessage("message.user.logout", null, locale))
                .build();
    }

    public void storeTokenInDB(String email, String token, TokenType type, UUID tokenPairId) {
        if(type.equals(TokenType.ACCESS_TOKEN) || type.equals(TokenType.REFRESH_TOKEN)) {
            Token tokenizedValue = Token.builder()
                    .tokenPairId(tokenPairId)
                    .email(email)
                    .tokenValue(token)
                    .tokenType(type)
                    .isBlacklisted(false)
                    .build();
            tokenRepo.save(tokenizedValue);
        } else {
            Token tokenizedValue = Token.builder()
                    .email(email)
                    .tokenValue(token)
                    .tokenType(type)
                    .build();
            tokenRepo.save(tokenizedValue);
        }
    }

    private boolean isPasswordExpired(String email) {
        Locale locale  = LocaleContextHolder.getLocale();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(messageSource.getMessage("message.user.emailNotFound", null, locale)));
        return user.getPasswordUpdateDate().plusDays(passwordExpirationDays).isBefore(LocalDateTime.now());
    }
}


