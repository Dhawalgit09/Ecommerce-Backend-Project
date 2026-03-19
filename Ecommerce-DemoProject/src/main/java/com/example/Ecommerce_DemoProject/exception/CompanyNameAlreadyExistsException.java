package com.example.Ecommerce_DemoProject.exception;

public class CompanyNameAlreadyExistsException extends BusinessException {

    public CompanyNameAlreadyExistsException(String company) {
        super("exception.company.nameExists", company);
    }
}
