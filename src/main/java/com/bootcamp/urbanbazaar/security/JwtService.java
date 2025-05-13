package com.bootcamp.urbanbazaar.security;

import com.bootcamp.urbanbazaar.enums.TokenType;
import com.bootcamp.urbanbazaar.repository.user.UserRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secret;

    private final UserRepo userRepo;

    /**
     *  Why I have chose to increase the size of the payload by adding tokenType
     *      - We have only 3 types of symmetric algorithm to sign, and I have 4 types of token
     *      - Using 4 different secret can lead to redundant code, as I have to create 4 different method for signkey, claims, extractClaim, etc.
     *      - Have to handle some complex login in scheduler for clean-up process
     *  Why I have used HS256?
     *      - It's symmetric hence I don't have need to maintain 2 types of tokens public, private [as I don't have different service to sign the token]
     *      - It's faster than other two algorithm [signing and verify]
     *      - Suited for lightweight apps
     *      - less secure than other two algorithms, but it's a good trade-off over speed for POC type of project
     */
    public String generateToken(String email, Integer expirationTime, TokenType tokenType ) {
        return Jwts.builder()
                .setSubject(email)
                .claim("tokenType", tokenType.name())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(Date.from(Instant.now().plus(Duration.ofMinutes(expirationTime))))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserName(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractTokenType(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("tokenType", String.class);
    }
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String userName = extractUserName(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

}
