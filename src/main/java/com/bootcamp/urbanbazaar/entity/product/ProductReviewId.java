package com.bootcamp.urbanbazaar.entity.product;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@EqualsAndHashCode
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ProductReviewId implements Serializable {
    private Long customerId;
    private Long productId;
}
