package com.example.Ecommerce_DemoProject.repository;

import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.entity.UserToken;
import com.example.Ecommerce_DemoProject.enums.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserTokenRepository extends JpaRepository<UserToken, UUID> {

    void deleteByUserAndTokenTypeAndIsUsedFalse(User user, TokenType tokenType);

    UserToken findByToken(String token);

    void deleteByUserAndTokenType(User user, TokenType tokenType);
}
