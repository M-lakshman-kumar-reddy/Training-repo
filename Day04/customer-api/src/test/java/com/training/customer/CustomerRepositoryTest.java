package com.training.customer;

import com.training.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class CustomerRepositoryTest {
    @Autowired CustomerRepository repository;

    @Test
    void partialNameAndEmailIgnoreStoredCase() {
        var first = repository.create("LaKSHman", "user@Example.com");
        var second = repository.create("Ravi", "Laksh@example.com");
        repository.create("Alice", "a@other.com");
        var page = repository.search("ksh", "", 0, 10, "id", "asc");
        assertThat(page.items()).containsExactly(first, second);
        assertThat(page.total()).isEqualTo(2);
    }

    @Test
    void sortBeforePagingAndCountAllMatches() {
        var first = repository.create("Anita", "a@test.com");
        repository.create("Ravi", "r@test.com");
        repository.create("anita", "b@test.com");
        var page = repository.search("test", "", 1, 1, "name", "desc");
        assertThat(page.items()).containsExactly(first);
        assertThat(page.total()).isEqualTo(3);
        assertThat(repository.search("test", "", 3, 1, "name", "desc").items()).isEmpty();
    }

    @Test
    void specialCharactersAreLiteral() {
        repository.create("Ravi", "r@test.com");
        assertThat(repository.search("%", "", 0, 10, "id", "asc").items()).isEmpty();
        assertThat(repository.search("_", "", 0, 10, "id", "asc").items()).isEmpty();
    }
}
