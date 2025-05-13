package com.bootcamp.urbanbazaar.entity.category;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class CategoryMetadataFieldValuesId implements Serializable {

    private Long categoryId;
    private Long categoryMetadataFieldId;

}
