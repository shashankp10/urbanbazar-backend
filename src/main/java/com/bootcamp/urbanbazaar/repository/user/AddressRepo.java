package com.bootcamp.urbanbazaar.repository.user;

import com.bootcamp.urbanbazaar.entity.user.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AddressRepo extends JpaRepository<Address, UUID> {
    @Query("SELECT a FROM Address a LEFT JOIN FETCH a.user WHERE a.id = :id")
    Optional<Address> findAddressById(@Param("id") UUID id);

}
