package com.example.Ecommerce_DemoProject.entity;

import jakarta.persistence.*;
import org.apache.catalina.User;

@Entity
@Table(name = "customer")
public class Customer extends BaseEntity {

    @Id
    private Long userId;

    @MapsId
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String contact;
}
