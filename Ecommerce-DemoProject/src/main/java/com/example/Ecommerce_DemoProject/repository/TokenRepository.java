package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TokenRepository extends JpaRepository<UserToken , UUID> {
}
