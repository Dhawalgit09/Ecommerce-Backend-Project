package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataField;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataFieldValues;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryMetadataFieldValuesRepository extends JpaRepository<CategoryMetadataFieldValues, UUID> {

    List<CategoryMetadataFieldValues> findByCategory(Category category);

    Optional<CategoryMetadataFieldValues> findByCategoryAndCategoryMetadataField(Category category,
                                                                                 CategoryMetadataField categoryMetadataField);
}
