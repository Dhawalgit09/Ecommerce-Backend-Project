package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findByNameAndParentCategory_Id(String name, UUID parentId);

    Optional<Category> findByNameAndParentCategoryIsNull(String name);

    Optional<Category> findById(UUID id);
}
