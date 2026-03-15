package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.CategoryMetadataFieldValues;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CategoryMetadataFieldValuesRepository extends JpaRepository<CategoryMetadataFieldValues, UUID> {
}
