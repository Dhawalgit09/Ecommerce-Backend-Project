package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    Page<Product> findBySellerAndIsDeletedFalse(
            User seller,
            Pageable pageable
    );

    @Query("SELECT p FROM Product p WHERE p.seller = :seller AND p.isDeleted = false " +
            "AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Product> searchSellerProducts(
            @Param("seller") User seller,
            @Param("query") String query,
            Pageable pageable
    );

    Page<Product> findByIsActiveTrueAndIsDeletedFalse(Pageable pageable);

    Page<Product> findByCategoryIdInAndIsActiveTrueAndIsDeletedFalse(
            List<UUID> categoryIds,
            Pageable pageable
    );

    Page<Product> findByCategoryIdIn(List<UUID> categoryIds, Pageable pageable);

    Page<Product> findBySellerId(UUID sellerId, Pageable pageable);

    Page<Product> findBySellerIdAndCategoryIdIn(UUID sellerId, List<UUID> categoryIds, Pageable pageable);

}
