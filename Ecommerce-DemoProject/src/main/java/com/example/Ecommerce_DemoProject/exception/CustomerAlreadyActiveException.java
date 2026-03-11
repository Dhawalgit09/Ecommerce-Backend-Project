package com.example.Ecommerce_DemoProject.exception;

public class CustomerAlreadyActiveException extends RuntimeException{

    public CustomerAlreadyActiveException(String message) {
        super(message);
    }
}
