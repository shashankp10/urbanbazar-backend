package com.bootcamp.urbanbazaar.repository.order;

import com.bootcamp.urbanbazaar.entity.order.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepo extends JpaRepository<Cart, Long> {
}
