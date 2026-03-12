package com.example.Ecommerce_DemoProject.exception;

public class CustomerAlreadyActiveException extends BusinessException{

    public CustomerAlreadyActiveException(String message) {
        super(message);
    }
}
