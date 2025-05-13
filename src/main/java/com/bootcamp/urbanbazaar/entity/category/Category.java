package com.bootcamp.urbanbazaar.entity.category;

import com.bootcamp.urbanbazaar.entity.audit.AuditEntity;
import com.bootcamp.urbanbazaar.entity.product.Product;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.util.Set;


@Getter
@Setter
@NoArgsConstructor
@Entity
public class Category extends AuditEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String name;


    // This is bidirectional self-join
    @ManyToOne
    @JoinColumn(name = "PARENT_CATEGORY_ID")
    @JsonBackReference
    private Category parentCategory;

    @OneToMany(mappedBy = "parentCategory", cascade = CascadeType.ALL)
    @JsonBackReference
    private Set<Category> subCategories;

    @OneToMany(mappedBy = "category",  cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<Product> products;

    @OneToMany(mappedBy = "category")
    private Set<CategoryMetadataFieldValues> categoryMetadataFieldValues;

}
