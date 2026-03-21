package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.ProductVariation;
import com.example.Ecommerce_DemoProject.repository.projection.SellerInventoryReminderProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ProductVariationRepository extends JpaRepository<ProductVariation, UUID> {

    @Query("""
    SELECT MIN(pv.price), MAX(pv.price)
    FROM ProductVariation pv
    WHERE pv.product.category.id IN :categoryIds
    AND pv.isActive = true
    """)
    List<Object[]> findPriceRangeByCategoryIds(List<UUID> categoryIds);


    boolean existsByProductAndMetadata(Product product, String metadata);

    Page<ProductVariation> findByProduct(Product product, Pageable pageable);

    List<ProductVariation> findByProduct(Product product);

    boolean existsByProductAndMetadataAndIdNot(Product product, String metadata, UUID id);

    List<ProductVariation> findByProductAndIsActiveTrue(Product product);

    boolean existsByProductAndIsActiveTrue(Product product);

    @Query("""
    SELECT
        u.email AS sellerEmail,
        u.firstName AS sellerFirstName,
        p.id AS productId,
        p.name AS productName,
        p.brand AS productBrand,
        pv.id AS variationId,
        pv.quantityAvailable AS quantityAvailable,
        pv.price AS price,
        pv.metadata AS metadata
    FROM ProductVariation pv
    JOIN pv.product p
    JOIN p.seller u
    WHERE pv.isDeleted = false
      AND pv.isActive = true
      AND pv.quantityAvailable > 0
      AND p.isDeleted = false
      AND p.isActive = true
      AND u.isDeleted = false
      AND u.isActive = true
    ORDER BY u.email ASC, p.name ASC, pv.id ASC
    """)
    List<SellerInventoryReminderProjection> findSellerInventoryReminderRows();

}
