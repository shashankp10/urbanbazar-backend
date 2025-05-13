package com.bootcamp.urbanbazaar.entity.user;

import com.bootcamp.urbanbazaar.enums.TokenType;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Token {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String email;
    private String tokenValue;
    @Enumerated(value = EnumType.STRING)
    private TokenType tokenType;

    // used to uniquely map access token and corresponding refresh token
    private UUID tokenPairId;

    private boolean isBlacklisted;
}
