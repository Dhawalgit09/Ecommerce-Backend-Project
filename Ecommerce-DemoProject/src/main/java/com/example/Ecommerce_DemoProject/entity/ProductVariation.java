package com.example.Ecommerce_DemoProject.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = "product_variation", uniqueConstraints = {
                @UniqueConstraint(columnNames = {"product_id", "metadata"})
        }
)public class ProductVariation extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity_available",nullable = false)
    private Integer quantityAvailable;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private String metadata;

    @Column(name = "primary_image_name")
    private String primaryImageName;

    @ElementCollection
    @CollectionTable(name = "product_variation_secondary_images")
    @Column(name = "image")
    private List<String> secondaryImages;

    @Column(name = "is_active")
    private Boolean isActive = false;
}
