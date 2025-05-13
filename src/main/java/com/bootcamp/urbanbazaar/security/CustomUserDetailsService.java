package com.bootcamp.urbanbazaar.security;

import com.bootcamp.urbanbazaar.repository.user.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepo userRepo;
    private final MessageSource messageSource;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.info("Attempting to load user by email: {}", email);
        Locale locale = LocaleContextHolder.getLocale();
        return userRepo.findByEmail(email)
            .map(CustomUserDetails::new)
            .orElseThrow(() -> {
                String message = messageSource.getMessage("error.user.not.found", new Object[]{email}, locale);
                log.warn("User not found: {}", email);
                return new UsernameNotFoundException(message);
            });
    }

}

