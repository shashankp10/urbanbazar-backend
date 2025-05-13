package com.bootcamp.urbanbazaar.entity.product;

import com.bootcamp.urbanbazaar.entity.audit.AuditEntity;
import com.bootcamp.urbanbazaar.entity.order.Cart;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Set;

@Entity
@Getter
@Setter
public class ProductVariation extends AuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private Long quantityAvailable;
    @Column(nullable = false)
    private BigDecimal price;
    @Column(columnDefinition = "JSON", nullable = false)
    private String metaData;
    @Column(nullable = false)
    private String primaryImageName;
    @Column(nullable = false)
    private boolean isActive;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "product_id")
    private Product product;

    @OneToMany(mappedBy = "productVariation")
    private Set<Cart> carts;
}
