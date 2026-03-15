package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.ProductVariation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductVariationRepository extends JpaRepository<ProductVariation, UUID> {
}
