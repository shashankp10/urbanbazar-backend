package com.bootcamp.urbanbazaar.repository.category;

import com.bootcamp.urbanbazaar.entity.category.CategoryMetadataField;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryMetadataFieldRepo extends JpaRepository<CategoryMetadataField, Long> {

    boolean existsByName(String name);

    @Query("SELECT c.id FROM CategoryMetadataField c WHERE c.name = :name")
    Long findIdByName(@Param("name") String name);

    Page<CategoryMetadataField> findAllByNameStartingWith(String name, Pageable pageable);


}
