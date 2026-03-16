package com.example.Ecommerce_DemoProject.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "category_metadata_field_values",uniqueConstraints = {
        @UniqueConstraint(
                columnNames = {"category_id","category_metadata_field_id"}
        )
}
)
public class CategoryMetadataFieldValues {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne
    @JoinColumn(name = "category_metadata_field_id", nullable = false)
    private CategoryMetadataField categoryMetadataField;

    @Column(nullable = false)
    private String fieldValues;
}
