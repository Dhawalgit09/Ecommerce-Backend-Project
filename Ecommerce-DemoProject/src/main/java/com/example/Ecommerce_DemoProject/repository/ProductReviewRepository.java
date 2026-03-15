package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProductReviewRepository extends JpaRepository<ProductReview, UUID> {
}
