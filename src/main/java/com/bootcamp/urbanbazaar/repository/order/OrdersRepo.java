package com.bootcamp.urbanbazaar.repository.order;

import com.bootcamp.urbanbazaar.entity.order.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdersRepo extends JpaRepository<Orders, Long> {
}
