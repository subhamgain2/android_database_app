package com.example.oic.crm;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(String email) {
        super("Customer not found: " + email);
    }
}
