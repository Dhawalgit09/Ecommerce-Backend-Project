package com.example.Ecommerce_DemoProject.exception;

public class CompanyNameAlreadyExistsException extends BusinessException {

    public CompanyNameAlreadyExistsException(String company) {
        super("Company name already exists" + company);
    }
}
