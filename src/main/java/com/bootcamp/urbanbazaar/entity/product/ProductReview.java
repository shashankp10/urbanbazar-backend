package com.bootcamp.urbanbazaar.entity.product;


import com.bootcamp.urbanbazaar.entity.audit.AuditEntity;
import com.bootcamp.urbanbazaar.entity.user.Customer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@NoArgsConstructor
public class ProductReview extends AuditEntity {

    @EmbeddedId
    private ProductReviewId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("productId")
    @JoinColumn(name = "product_id")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("customerId")
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(nullable = false)
    private String review;

    @Column(nullable = false)
    private Double rating;

    public ProductReview(Product product, Customer customer, String review, Double rating) {
        this.id = new ProductReviewId(product.getId(), customer.getId());
        this.review = review;
        this.rating = rating;
    }
}
