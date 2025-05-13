package com.bootcamp.urbanbazaar.repository.user;

import com.bootcamp.urbanbazaar.entity.user.Token;
import com.bootcamp.urbanbazaar.enums.TokenType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TokenRepo extends JpaRepository<Token, UUID> {
    Optional<Token> findByEmailAndTokenType(String email, TokenType tokenType);

    Optional<List<Token>> findAllByEmailAndTokenType(String email, TokenType tokenType);

    Optional<List<Token>> findByTokenPairId(UUID tokenPairId);

    Optional<Token> findByTokenValue(String tokenValue);

    List<Token> findAll();

    @Query("SELECT t.tokenPairId FROM Token t WHERE t.tokenValue = :tokenValue AND t.tokenType = :tokenType")
    Optional<UUID> findTokenPairIdByTokenValueAndTokenType(@Param("tokenValue") String tokenValue,
                                                           @Param("tokenType") TokenType tokenType);

    @Modifying
    @Transactional
    @Query("DELETE FROM Token t WHERE t.email = :email AND t.tokenType = :tokenType")
    void deleteToken(@Param("email") String email, @Param("tokenType") TokenType tokenType);


}
