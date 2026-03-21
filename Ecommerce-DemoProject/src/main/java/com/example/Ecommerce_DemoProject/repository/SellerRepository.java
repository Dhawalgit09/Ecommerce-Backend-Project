package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.Seller;
import com.example.Ecommerce_DemoProject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SellerRepository extends JpaRepository<Seller, UUID> {

    Optional<Seller> findByGst(String gst);

    Optional<Seller> findByCompanyNameIgnoreCase(String companyName);

    Page<Seller> findByUserEmailContainingIgnoreCase(String email, Pageable pageable);

    boolean existsByCompanyContact(String companyContact);

    Optional<Seller> findByUserId(UUID userId);
}
