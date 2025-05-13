package com.bootcamp.urbanbazaar.repository.user;

import com.bootcamp.urbanbazaar.entity.user.Roles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepo extends JpaRepository<Roles, Long> {
    Optional<Roles> findByAuthority(String authority);
}
