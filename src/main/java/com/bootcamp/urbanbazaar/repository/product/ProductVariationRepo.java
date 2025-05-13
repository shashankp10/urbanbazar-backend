package com.bootcamp.urbanbazaar.repository.product;

import com.bootcamp.urbanbazaar.entity.product.Product;
import com.bootcamp.urbanbazaar.entity.product.ProductVariation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductVariationRepo extends JpaRepository<ProductVariation, Long> {

    Page<ProductVariation> findByCreatedBy(String createdBy, Pageable pageable);

    List<ProductVariation> findAllByProduct(Product product);

    @Query("SELECT pv FROM ProductVariation pv WHERE pv.product.id = :productId")
    List<ProductVariation> findVariationsByProductId(@Param("productId") Long productId);

    @Query("SELECT pv.metaData FROM ProductVariation pv WHERE pv.product.id = :productId")
    List<String> findMetaDataByProductId(@Param("productId") Long productId);

    @Query("SELECT p.createdBy FROM ProductVariation p WHERE p.id = :id")
    String findCreatedById(@Param("id") Long id);

    Page<ProductVariation> findByCreatedByAndProduct_IdAndIsActiveTrue(String createdBy, Long productId, Pageable pageable);

}

