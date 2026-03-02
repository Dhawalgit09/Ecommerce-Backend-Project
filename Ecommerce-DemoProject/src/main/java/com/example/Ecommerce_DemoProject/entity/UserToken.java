package com.example.Ecommerce_DemoProject.entity;

import com.example.Ecommerce_DemoProject.enums.TokenType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_tokens")
public class UserToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String token;

    @Enumerated(EnumType.STRING)
    private TokenType tokenType;

    private LocalDateTime expiryDate;

    private Boolean isUsed = false;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
