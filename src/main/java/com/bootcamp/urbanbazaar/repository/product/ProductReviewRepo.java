package com.bootcamp.urbanbazaar.repository.product;

import com.bootcamp.urbanbazaar.entity.product.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductReviewRepo extends JpaRepository<ProductReview, Long> {
}
