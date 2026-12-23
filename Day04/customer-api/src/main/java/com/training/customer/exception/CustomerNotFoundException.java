package com.training.customer.exception;

public class CustomerNotFoundException extends RuntimeException {
    public CustomerNotFoundException(long id) {
        super("Customer with ID " + id + " not found");
    }
}
