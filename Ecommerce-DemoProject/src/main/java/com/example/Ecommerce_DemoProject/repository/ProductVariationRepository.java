package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.ProductVariation;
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

}
