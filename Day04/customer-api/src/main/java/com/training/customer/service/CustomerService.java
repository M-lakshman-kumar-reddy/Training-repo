package com.training.customer.service;

import com.training.customer.dto.CustomerPage;
import com.training.customer.dto.CustomerRequest;
import com.training.customer.dto.CustomerResponse;
import com.training.customer.exception.CustomerNotFoundException;
import com.training.customer.exception.InvalidParameterException;
import com.training.customer.model.Customer;
import com.training.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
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

        List<Customer> matches = repository.findAll().stream()
                .filter(c -> c.name().toLowerCase(Locale.ROOT).contains(term)
                        || c.email().toLowerCase(Locale.ROOT).contains(term))
                .filter(c -> host.isEmpty() || c.email().toLowerCase(Locale.ROOT).endsWith("@" + host))
                .sorted(sortOrder(sortBy, direction))
                .toList();

        int total = matches.size();
        List<CustomerResponse> items = matches.stream()
                .skip((long) page * size)
                .limit(size)
                .map(this::toResponse)
                .toList();
        return new CustomerPage(items, page, size, total, Math.ceilDiv(total, size));
    }

    private Comparator<Customer> sortOrder(String field, String direction) {
        Comparator<Customer> order = switch (field) {
            case "id" -> Comparator.comparing(Customer::id);
            case "name" -> Comparator.comparing(Customer::name, String.CASE_INSENSITIVE_ORDER);
            case "email" -> Comparator.comparing(Customer::email, String.CASE_INSENSITIVE_ORDER);
            default -> throw new InvalidParameterException("sortBy", "Sort by id, name or email");
        };
        if (direction.equals("desc")) {
            order = order.reversed();
        } else if (!direction.equals("asc")) {
            throw new InvalidParameterException("direction", "Direction must be asc or desc");
        }
        // Equal names or emails always use ascending ID.
        return order.thenComparing(Customer::id);
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.id(), customer.name(), customer.email());
    }
}
