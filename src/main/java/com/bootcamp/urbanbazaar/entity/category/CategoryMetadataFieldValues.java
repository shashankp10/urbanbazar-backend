package com.bootcamp.urbanbazaar.entity.category;

import com.bootcamp.urbanbazaar.entity.audit.AuditEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class CategoryMetadataFieldValues extends AuditEntity {

    @EmbeddedId
    private CategoryMetadataFieldValuesId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("categoryMetadataFieldId")
    @JoinColumn(name = "category_metadata_field_id")
    private CategoryMetadataField categoryMetadataField;

    @Column(nullable = false)
    private String fieldValues;

    public CategoryMetadataFieldValues(Category category, CategoryMetadataField categoryMetadataField, String fieldValues) {
        this.id = new CategoryMetadataFieldValuesId(category.getId(), categoryMetadataField.getId());
        this.category = category;
        this.categoryMetadataField = categoryMetadataField;
        this.fieldValues = fieldValues;
    }

}
