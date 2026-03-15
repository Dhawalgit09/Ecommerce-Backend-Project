package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
}
