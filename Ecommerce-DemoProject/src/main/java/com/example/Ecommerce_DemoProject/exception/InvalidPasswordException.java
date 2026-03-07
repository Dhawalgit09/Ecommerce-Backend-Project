package com.example.Ecommerce_DemoProject.exception;

import jakarta.persistence.criteria.CriteriaBuilder;

public class InvalidPasswordException extends BusinessException {
    public InvalidPasswordException(String message) {
        super(message);
    }
}
