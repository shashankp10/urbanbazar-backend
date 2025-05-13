package com.bootcamp.urbanbazaar.entity.order;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class CartId implements Serializable {
    private Long customerId;
    private Long productVariationId;
}
