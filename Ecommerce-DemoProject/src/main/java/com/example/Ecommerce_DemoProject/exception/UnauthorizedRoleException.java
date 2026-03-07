package com.example.Ecommerce_DemoProject.exception;

public class UnauthorizedRoleException extends BusinessException{
    public UnauthorizedRoleException(String message) {
        super(message);
    }
}
