package com.bootcamp.urbanbazaar.repository.category;

import com.bootcamp.urbanbazaar.entity.category.Category;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValues;
import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataFieldValuesId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryMetadataFieldValuesRepo extends JpaRepository<CategoryMetadataFieldValues, Long> {
    List<CategoryMetadataFieldValues> findByCategory(Category category);

    Optional<CategoryMetadataFieldValues> findById(CategoryMetadataFieldValuesId id);
}
