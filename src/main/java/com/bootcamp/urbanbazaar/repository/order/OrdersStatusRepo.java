package com.bootcamp.urbanbazaar.repository.order;

import com.bootcamp.urbanbazaar.entity.order.OrdersStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdersStatusRepo extends JpaRepository<OrdersStatus, Long> {
}