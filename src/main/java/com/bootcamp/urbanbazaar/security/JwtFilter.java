package com.bootcamp.urbanbazaar.security;

import com.bootcamp.urbanbazaar.entity.user.Token;
import com.bootcamp.urbanbazaar.enums.TokenType;
import com.bootcamp.urbanbazaar.exception.customException.InvalidResourceException;
import com.bootcamp.urbanbazaar.exception.entity.ErrorResponse;
import com.bootcamp.urbanbazaar.repository.user.TokenRepo;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userService;
    private final TokenRepo tokenRepo;
    private final ObjectMapper mapper;
    private final MessageSource messageSource;

    Locale locale = LocaleContextHolder.getLocale();

    private static final Set<String> WHITELISTED_PATH_PREFIXES = Set.of(
            "/api/auth/customer/register",
            "/api/auth/customer/activate",
            "/api/auth/customer/re-active",
            "/api/auth/seller/register",
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/customer/forgot-password",
            "/api/auth/customer/reset-password",
            "/api/images/users",
            "/swagger-ui.html",
            "/swagger-ui/",
            "/v3/api-docs",
            "/v3/api-docs/",
            "/actuator/"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return WHITELISTED_PATH_PREFIXES.stream().anyMatch(path::startsWith);
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        try {
            // Extract and process token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                ErrorResponse errorResponse = new ErrorResponse(
                        HttpServletResponse.SC_UNAUTHORIZED, messageSource.getMessage("error.auth.missing", null, locale)

                );
                response.setStatus(errorResponse.getStatusCode());
                mapper.writeValue(response.getWriter(), errorResponse);
                return;
            }


            String token = authHeader.substring(7);
            String username = jwtService.extractUserName(token);

            String tokenType = jwtService.extractTokenType(token);

            // Check if token is blacklisted
            boolean isBlacklisted = tokenRepo.findByTokenValue(token)
                    .map(Token::isBlacklisted)
                    .orElseThrow(() -> new InvalidResourceException(messageSource.getMessage("error.token.invalid", null, locale)));

            if (isBlacklisted || !tokenType.equals(TokenType.ACCESS_TOKEN.toString())) {
                throw new InvalidResourceException(messageSource.getMessage("error.token.invalid", null, locale));
            }

            // Authenticate user if needed
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userService.loadUserByUsername(username);
                if (jwtService.validateToken(token, userDetails)) {
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }

            filterChain.doFilter(request, response);
        } catch (ExpiredJwtException | SignatureException | MalformedJwtException | InvalidResourceException ex) {
            log.warn("JWT processing failed: {}", ex.getMessage());
            respondWithError(response, HttpServletResponse.SC_UNAUTHORIZED, messageSource.getMessage("error.token.invalid", null, locale));
        } catch (Exception ex) {
            log.error("Unexpected error in filter", ex);
            respondWithError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, messageSource.getMessage("error.internal.server", null, locale));
        }
    }

    private void respondWithError(HttpServletResponse response, int status, String messageKey) throws IOException {
        Locale locale = LocaleContextHolder.getLocale();
        String message = messageSource.getMessage(messageKey, null, messageKey, locale);

        ErrorResponse errorResponse = new ErrorResponse(status, message);
        response.setStatus(status);
        mapper.writeValue(response.getWriter(), errorResponse);
    }

}
