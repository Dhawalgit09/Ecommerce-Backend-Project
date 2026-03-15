package com.example.Ecommerce_DemoProject.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "product")
public class Product extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "seller_user_id", nullable = false)
    private User seller;

    @Column(nullable = false)
    private String name;

    private String description;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    private String brand;

    @Column(name = "is_cancellable")
    private Boolean isCancellable;

    @Column(name = "is_returnable")
    private Boolean isReturnable;

    @Column(name = "is_active")
    private Boolean isActive = false;

    @OneToMany(mappedBy = "product",fetch = FetchType.LAZY)
    @BatchSize(size = 10)
    private List<ProductVariation> variations;

    @OneToMany(mappedBy = "product")
    private List<ProductReview> reviews;
}
