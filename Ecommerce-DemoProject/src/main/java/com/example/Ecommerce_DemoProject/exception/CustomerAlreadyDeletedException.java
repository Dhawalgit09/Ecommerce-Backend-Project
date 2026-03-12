package com.example.Ecommerce_DemoProject.exception;

public class CustomerAlreadyDeletedException extends BusinessException{
    public CustomerAlreadyDeletedException(String message) {
        super(message);
    }
}
