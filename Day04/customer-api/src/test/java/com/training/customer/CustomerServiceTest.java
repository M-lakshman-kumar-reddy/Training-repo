package com.training.customer;

import com.training.customer.exception.InvalidParameterException;
import com.training.customer.model.Customer;
import com.training.customer.repository.CustomerRepository;
import com.training.customer.repository.CustomerRepository.Page;
import com.training.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
    @Mock CustomerRepository repository;
    @InjectMocks CustomerService service;

    @ParameterizedTest
    @ValueSource(strings = {"laksh", "gmail"})
    void forwardsSearchAndMapsPage(String term) {
        var customer = new Customer(7L, "Lakshman", "user@gmail.com");
        when(repository.search(term, "", 1, 2, "name", "desc"))
                .thenReturn(new Page(List.of(customer), 3));

        var result = service.search(" " + term + " ", 1, 2, "name,desc");

        assertThat(result.items()).singleElement().satisfies(item -> {
            assertThat(item.id()).isEqualTo(7L);
            assertThat(item.email()).isEqualTo(customer.email());
        });
        assertThat(result.totalPages()).isEqualTo(2);
        verify(repository).search(term, "", 1, 2, "name", "desc");
    }

    @Test
    void emptySearchUsesDefaultOrder() {
        when(repository.search("none", "", 0, 10, "id", "asc")).thenReturn(new Page(List.of(), 0));
        assertThat(service.search("NONE", 0, 10, null).items()).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void rejectsMissingKeyword(String keyword) {
        assertThatThrownBy(() -> service.search(keyword, 0, 10, null))
                .isInstanceOf(InvalidParameterException.class);
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @CsvSource({"-1,10,'id,asc'", "0,0,'id,asc'", "0,101,'id,asc'", "0,1,name",
            "0,1,'age,asc'", "0,1,'email,wrong'"})
    void rejectsInvalidOptions(int page, int size, String sort) {
        assertThatThrownBy(() -> service.search("a", page, size, sort))
                .isInstanceOf(InvalidParameterException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void databaseFailureIsNotAnEmptyResult() {
        var failure = new IllegalStateException("Unavailable");
        when(repository.search("a", "", 0, 10, "id", "asc")).thenThrow(failure);
        assertThatThrownBy(() -> service.search("a", 0, 10, null)).isSameAs(failure);
    }
}
