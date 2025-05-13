package com.bootcamp.urbanbazaar.entity.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
public class OrdersStatus {
    @Id
    private Long ordersProductId;

    @ManyToOne(cascade = CascadeType.ALL)
    @MapsId
    @JoinColumn(name = "orders_product_id")
    private OrdersProduct ordersProduct;

    @Column(nullable = false)
    private String fromStatus;

    @Column(nullable = false)
    private String toStatus;

    @Column(nullable = false)
    private String transitionNotesComments;

    @Column(nullable = false)
    private LocalDateTime transitionDate;


}
