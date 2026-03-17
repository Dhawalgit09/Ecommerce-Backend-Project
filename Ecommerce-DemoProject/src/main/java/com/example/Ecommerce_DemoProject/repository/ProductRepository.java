package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsByCategory_Id(UUID categoryId);

    @Query("""
    SELECT DISTINCT p.brand
    FROM Product p
    WHERE p.category.id IN :categoryIds
    AND p.isActive = true
    """)
    List<String> findDistinctBrandsByCategoryIds(List<UUID> categoryIds);

    boolean existsByNameAndBrandAndCategoryAndSeller(
            String name,
            String brand,
            Category category,
            User seller
    );

}
