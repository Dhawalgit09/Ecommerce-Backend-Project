package com.example.Ecommerce_DemoProject.exception;

import tools.jackson.databind.util.TypeKey;

public class TokenExpiredException extends BusinessException{
    public TokenExpiredException(String message) {
        super(message);
    }
}
