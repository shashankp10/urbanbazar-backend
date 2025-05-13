package com.bootcamp.urbanbazaar.entity.order;

import com.bootcamp.urbanbazaar.entity.product.ProductVariation;
import com.bootcamp.urbanbazaar.entity.user.Customer;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Cart {

    @EmbeddedId
    private CartId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("customerId")
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productVariationId")
    @JoinColumn(name = "product_variation_id")
    private ProductVariation productVariation;

    @PositiveOrZero
    private Long quantity;
    @NotNull(message = "wishlist cannot be marked null")
    private Boolean isWishlistItem;

    public Cart(Customer customer, ProductVariation productVariation, Long quantity, boolean isWishlistItem) {
        this.id = new CartId(customer.getId(), productVariation.getId());
        this.customer = customer;
        this.productVariation = productVariation;
        this.quantity = quantity;
        this.isWishlistItem = isWishlistItem;
    }
}

