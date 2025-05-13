package com.bootcamp.urbanbazaar.repository.user;

import com.bootcamp.urbanbazaar.entity.user.Seller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerRepo extends JpaRepository<Seller, Long> {
    Optional<Seller> findByEmail(String email);

    boolean existsByGst(String gst);

    boolean existsByCompanyName(String companyName);

    Page<Seller> findByEmailContaining(String email, Pageable pageable);
}
