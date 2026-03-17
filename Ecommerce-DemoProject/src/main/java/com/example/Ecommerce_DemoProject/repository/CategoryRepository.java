package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findByNameAndParentCategory_Id(String name, UUID parentId);

    Optional<Category> findByNameAndParentCategoryIsNull(String name);

    Optional<Category> findById(UUID id);

    @Query("SELECT c FROM Category c WHERE c.children IS EMPTY")
    List<Category> findLeafCategories();

    List<Category> findByParentCategoryIsNull();

    List<Category> findByParentCategory(Category category);

    boolean existsByParentCategory(Category category);

}
