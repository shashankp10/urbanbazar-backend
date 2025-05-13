package com.bootcamp.urbanbazaar.repository.order;

import com.bootcamp.urbanbazaar.entity.order.OrdersProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrdersProductRepo extends JpaRepository<OrdersProduct, Long> {
}
