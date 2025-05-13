package com.bootcamp.urbanbazaar.jobs;

import com.bootcamp.urbanbazaar.entity.user.Token;
import com.bootcamp.urbanbazaar.repository.user.TokenRepo;
import com.bootcamp.urbanbazaar.security.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {

    private final TokenRepo tokenRepo;
    private final JwtService jwtService;

    @Scheduled(cron = "0 */30 * * * *") // Runs every 30 minutes
    public void cleanupExpiredTokens() {
        log.info("Starting expired token cleanup job");
        long deletedTokens = 0;
        long validTokens = 0;

        // Delete all the expired, malformed or blacklisted tokens
        List<Token> allTokens = tokenRepo.findAll();
        for (Token token : allTokens) {
            try {
                String tokenValue = token.getTokenValue();
                if (tokenValue.startsWith("Bearer ")) {
                    tokenValue = tokenValue.substring(7);
                }

                if (jwtService.isTokenExpired(tokenValue) || token.isBlacklisted()) {
                    tokenRepo.delete(token);
                    deletedTokens++;
                    log.debug("Deleted expired token");
                } else {
                    validTokens++;
                    log.debug("Token still valid");
                }
            } catch (ExpiredJwtException e) {
                tokenRepo.delete(token);
                deletedTokens++;
                log.debug("Deleted token with ExpiredJwtException");
            }
            catch (Exception e) {
                log.error("Error processing token: {}", e.getMessage(), e);
                tokenRepo.delete(token);  // for malformed tokens
                deletedTokens++;
            }
        }

        log.info("Expired token cleanup completed. Deleted tokens: {}, Valid tokens remaining: {}", deletedTokens, validTokens);
    }
}
