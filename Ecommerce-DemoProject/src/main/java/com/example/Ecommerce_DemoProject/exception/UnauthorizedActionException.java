package com.example.Ecommerce_DemoProject.exception;

import java.nio.file.AccessDeniedException;

public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}
