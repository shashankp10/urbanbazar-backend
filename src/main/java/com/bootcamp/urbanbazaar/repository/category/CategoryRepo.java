package com.bootcamp.urbanbazaar.repository.category;

import com.bootcamp.urbanbazaar.entity.category.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepo extends JpaRepository<Category, Long> {
    boolean existsByNameAndParentCategory(String name, Category parentCategory);

    List<Category> findByParentCategory(Category parentCategory);

    Page<Category> findAllByNameStartingWith(String name, Pageable pageable);

    @Query("SELECT c.parentCategory FROM Category c WHERE c.id = :childId")
    Optional<Category> findParentCategoryById(@Param("childId") Long childId);

    @Query(value = "SELECT * FROM category WHERE id = :categoryId", nativeQuery = true)
    Optional<Category> findCategoryById(@Param("categoryId") Long categoryId);

    @Query(value = """
                SELECT cmf.name
                FROM category_metadata_field cmf
                JOIN category_metadata_field_values cmfv ON cmf.id = cmfv.category_metadata_field_id
                WHERE cmfv.category_id = :categoryId
            """, nativeQuery = true)
    List<String> getAllFieldByCategoryId(@Param("categoryId") Long categoryId);

}
