package com.bootcamp.urbanbazaar.repository.user;

import com.bootcamp.urbanbazaar.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findById(Long id);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.isActive=:isActive WHERE u.id=:id")
    void updateActiveStatus(@Param("id") Long id, @Param("isActive") Boolean isActive);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.password = :password, u.passwordUpdateDate = :passwordUpdateDate WHERE u.email = :email")
    void updatePassword(@Param("email") String email, @Param("password") String password,
                        @Param("passwordUpdateDate") LocalDateTime passwordUpdateDate);

    @Query("SELECT u.isActive FROM User u WHERE u.id = :id")
    Optional<Boolean> findIsActiveById(@Param("id") Long id);

    @Query("SELECT u.email FROM User u WHERE u.id = :id")
    Optional<String> findEmailById(@Param("id") Long id);

    @Query("SELECT u.firstName FROM User u WHERE u.email = :email")
    Optional<String> findFirstNameByEmail(@Param("email") String email);

}
