package com.bootcamp.urbanbazaar.entity.product;

import com.bootcamp.urbanbazaar.entity.audit.AuditEntity;
import com.bootcamp.urbanbazaar.entity.category.Category;
import com.bootcamp.urbanbazaar.entity.user.Seller;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.*;

import java.util.Set;

@Entity
@Getter
@Setter
@Table(
    name = "product",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_product_name_brand_category_seller",
            columnNames = { "name", "brand", "category_id", "seller_id" }
        )
    }
)
@SQLDelete(sql = "UPDATE product SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
public class Product extends AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private boolean isCancellable;
    @Column(nullable = false)
    private boolean isReturnable;
    @Column(nullable = false)
    private boolean isActive;
    @Column(nullable = false)
    private boolean isDeleted;

    @ManyToOne
    @JoinColumn(name = "seller_id")
    private Seller seller;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "product")
    private Set<ProductVariation> productVariations;

}
