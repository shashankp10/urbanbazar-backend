package com.bootcamp.urbanbazaar.dto.response;

import com.bootcamp.urbanbazaar.entity.user.Seller;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String brand;
    private Boolean isActive;
    private CategoryResponse category;
    private String description;
    private Boolean isCancellable;
    private Boolean isReturnable;
    private Long sellerId;
}
