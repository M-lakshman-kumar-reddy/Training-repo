package com.training.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CustomerRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "Email is required")
        @Email(regexp = "[^\\s@]+@[^\\s@]+\\.[^\\s@]+", message = "Enter a valid email") String email) {

    public CustomerRequest {
        name = clean(name);
        email = clean(email);
    }

    // @NotBlank handles missing values. @Email checks only supplied text.
    private static String clean(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }
}
