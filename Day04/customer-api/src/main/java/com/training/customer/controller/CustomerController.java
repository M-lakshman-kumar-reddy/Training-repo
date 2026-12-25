package com.training.customer.controller;

import com.training.customer.dto.ApiResponse;
import com.training.customer.dto.CustomerPage;
import com.training.customer.dto.CustomerRequest;
import com.training.customer.dto.CustomerResponse;
import com.training.customer.exception.InvalidParameterException;
import com.training.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<CustomerPage> findAll(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String domain,
            @Parameter(schema = @Schema(type = "integer", minimum = "0", defaultValue = "0"))
            @RequestParam(required = false) String page,
            @Parameter(schema = @Schema(type = "integer", minimum = "1", maximum = "100", defaultValue = "10"))
            @RequestParam(required = false) String size,
            @Parameter(schema = @Schema(allowableValues = {"id", "name", "email"}, defaultValue = "id"))
            @RequestParam(required = false) String sortBy,
            @Parameter(schema = @Schema(allowableValues = {"asc", "desc"}, defaultValue = "asc"))
            @RequestParam(required = false) String direction) {
        int pageNumber = number("page", page, 0);
        int pageSize = number("size", size, 10);
        String field = sortBy == null ? "id" : sortBy.strip();
        String order = direction == null ? "asc" : direction.strip();
        CustomerPage result = service.findAll(search, domain, pageNumber, pageSize, field, order);
        return ApiResponse.success(200, "Customers retrieved successfully", result);
    }

    @GetMapping("/search")
    public ApiResponse<CustomerPage> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String page,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String sort) {
        var result = service.search(keyword, number("page", page, 0), number("size", size, 10), sort);
        return ApiResponse.success(200, "Customers retrieved successfully", result);
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerResponse> findById(@PathVariable String id) {
        return ApiResponse.success(200, "Customer retrieved successfully", service.findById(customerId(id)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return ApiResponse.success(201, "Customer created successfully", service.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerResponse> update(@PathVariable String id, @Valid @RequestBody CustomerRequest request) {
        return ApiResponse.success(200, "Customer updated successfully", service.update(customerId(id), request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.delete(customerId(id));
    }

    private long customerId(String value) {
        try {
            long id = Long.parseLong(value);
            if (id <= 0) {
                throw new InvalidParameterException("id", "Customer ID must be greater than zero");
            }
            return id;
        } catch (NumberFormatException ex) {
            throw new InvalidParameterException("id", "Enter a decimal customer ID");
        }
    }

    // Defaults apply only to omitted parameters. An explicit empty value is invalid.
    private int number(String parameter, String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value.strip());
        } catch (NumberFormatException ex) {
            throw new InvalidParameterException(parameter, "Enter a whole number");
        }
    }
}
