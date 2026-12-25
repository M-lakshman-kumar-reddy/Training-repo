package com.training.customer.service;

import com.training.customer.dto.CustomerPage;
import com.training.customer.dto.CustomerRequest;
import com.training.customer.dto.CustomerResponse;
import com.training.customer.exception.CustomerNotFoundException;
import com.training.customer.exception.InvalidParameterException;
import com.training.customer.model.Customer;
import com.training.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public CustomerResponse create(CustomerRequest request) {
        return toResponse(repository.create(request.name(), request.email()));
    }

    public CustomerResponse findById(long id) {
        Customer customer = repository.findById(id);
        if (customer == null) {
            throw new CustomerNotFoundException(id);
        }
        return toResponse(customer);
    }

    public CustomerResponse update(long id, CustomerRequest request) {
        Customer customer = new Customer(id, request.name(), request.email());
        if (!repository.update(customer)) {
            throw new CustomerNotFoundException(id);
        }
        return toResponse(customer);
    }

    public void delete(long id) {
        if (!repository.delete(id)) {
            throw new CustomerNotFoundException(id);
        }
    }

    public CustomerPage findAll(String search, String domain, int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new InvalidParameterException("page", "Page must be zero or greater");
        }
        if (size < 1 || size > 100) {
            throw new InvalidParameterException("size", "Size must be between 1 and 100");
        }

        String term = search.strip().toLowerCase(Locale.ROOT);
        String host = domain.strip().toLowerCase(Locale.ROOT);

        if (!List.of("id", "name", "email").contains(sortBy)) {
            throw new InvalidParameterException("sortBy", "Sort by id, name or email");
        }
        if (!direction.equals("asc") && !direction.equals("desc")) {
            throw new InvalidParameterException("direction", "Direction must be asc or desc");
        }

        var result = repository.search(term, host, page, size, sortBy, direction);
        var items = result.items().stream().map(this::toResponse).toList();
        return new CustomerPage(items, page, size, result.total(), Math.toIntExact(Math.ceilDiv(result.total(), size)));
    }

    public CustomerPage search(String keyword, int page, int size, String sort) {
        if (keyword == null || keyword.isBlank()) {
            throw new InvalidParameterException("keyword", "Enter a search keyword");
        }
        String[] parts = (sort == null ? "id,asc" : sort).split(",", -1);
        if (parts.length != 2) {
            throw new InvalidParameterException("sort", "Use field,direction");
        }
        return findAll(keyword, "", page, size, parts[0].strip(), parts[1].strip());
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.id(), customer.name(), customer.email());
    }
}
