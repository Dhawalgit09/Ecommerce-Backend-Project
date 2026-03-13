package com.example.Ecommerce_DemoProject.exception;

import javax.management.RuntimeMBeanException;

public class UserAlreadyDeletedException extends RuntimeException {
    public UserAlreadyDeletedException(String message) {
        super(message);
    }
}
