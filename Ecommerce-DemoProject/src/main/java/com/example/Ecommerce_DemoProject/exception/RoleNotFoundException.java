package com.example.Ecommerce_DemoProject.exception;

public class RoleNotFoundException extends BusinessException {

    public RoleNotFoundException(String role) {
        super("Role not found: " + role);
    }
}