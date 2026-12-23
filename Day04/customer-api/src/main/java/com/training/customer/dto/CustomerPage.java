package com.training.customer.dto;

import java.util.List;

public record CustomerPage(List<CustomerResponse> items, int page, int size, long totalElements, int totalPages) {
}
