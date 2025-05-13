package com.bootcamp.urbanbazaar.repository.product;

import com.bootcamp.urbanbazaar.entity.category.Category;
import com.bootcamp.urbanbazaar.entity.product.Product;
import com.bootcamp.urbanbazaar.entity.user.Seller;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface ProductRepo extends JpaRepository<Product, Long> {
    Boolean existsByNameAndBrandAndCategoryAndSeller(String name, String brand, Category category, Seller seller);

    Page<Product> findBySeller(Seller seller, Pageable pageable);

    List<Product> findAllByCategory(Category category);

    @Query(value = "SELECT * FROM product WHERE id = :productId", nativeQuery = true)
    Optional<Product> findProductById(@Param("productId") Long productId);

    @Query("SELECT p.createdBy FROM Product p WHERE p.id = :id")
    String findCreatedById(@Param("id") Long id);

    @Query(
            value = """
                    SELECT * FROM product p
                    WHERE p.seller_id = :sellerId
                      AND (:brand IS NULL OR p.brand = :brand)
                      AND (:name IS NULL OR LOWER(p.name) LIKE CONCAT('%', LOWER(:name), '%'))
                      AND (:isCancellable IS NULL OR p.is_cancellable = :isCancellable)
                      AND (:isReturnable IS NULL OR p.is_returnable = :isReturnable)
                    """,
            countQuery = """
                    SELECT COUNT(*) FROM product p
                    WHERE p.seller_id = :sellerId
                      AND (:brand IS NULL OR p.brand = :brand)
                      AND (:name IS NULL OR LOWER(p.name) LIKE CONCAT('%', LOWER(:name), '%'))
                      AND (:isCancellable IS NULL OR p.is_cancellable = :isCancellable)
                      AND (:isReturnable IS NULL OR p.is_returnable = :isReturnable)
                    """,
            nativeQuery = true
    )
    Page<Product> filterProducts(
            @Param("sellerId") Long sellerId,
            @Param("brand") String brand,
            @Param("name") String name,
            @Param("isCancellable") Boolean isCancellable,
            @Param("isReturnable") Boolean isReturnable,
            Pageable pageable
    );

    Page<Product> findByBrandAndCategory_Id(String brand, Long categoryId, Pageable pageable);

    Page<Product> findByCategory_IdAndIsActiveTrue(Long categoryId, Pageable pageable);

    Page<Product> findAllByIsActiveTrue(Pageable pageable);

    Page<Product> findAllByCategory_IdAndIsActiveTrue(Long categoryId, Pageable pageable);

    Page<Product> findAllBySeller_IdAndIsActiveTrue(Long sellerId, Pageable pageable);

    Page<Product> findAllBySeller_IdAndCategory_IdAndIsActiveTrue(Long sellerId, Long categoryId, Pageable pageable);

    boolean existsByCategory(Category category);

}
