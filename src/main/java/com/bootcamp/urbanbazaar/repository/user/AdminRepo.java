package com.bootcamp.urbanbazaar.repository.user;

import com.bootcamp.urbanbazaar.entity.user.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepo extends JpaRepository<Admin, Long> {
}
