package com.training.customer.repository;

import com.training.customer.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Repository
public class CustomerRepository {
    private static final RowMapper<Customer> ROW = (rs, index) ->
            new Customer(rs.getLong("id"), rs.getString("name"), rs.getString("email"));

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public CustomerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("customers")
                .usingColumns("name", "email").usingGeneratedKeyColumns("id");
    }

    public Customer create(String name, String email) {
        long id = insert.executeAndReturnKey(Map.of("name", name, "email", email)).longValue();
        return new Customer(id, name, email);
    }

    public Customer findById(long id) {
        return jdbc.query("SELECT * FROM customers WHERE id = ?", ROW, id).stream().findFirst().orElse(null);
    }

    public boolean update(Customer customer) {
        return jdbc.update("UPDATE customers SET name = ?, email = ? WHERE id = ?",
                customer.name(), customer.email(), customer.id()) == 1;
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM customers WHERE id = ?", id) == 1;
    }

    public record Page(List<Customer> items, long total) {}

    @Transactional(readOnly = true, isolation = Isolation.SERIALIZABLE)
    public Page search(String term, String domain, int page, int size, String field, String direction) {
        // LOCATE treats % and _ as literal characters.
        String filter = """
                 FROM customers
                 WHERE (LOCATE(?, LOWER(name)) > 0 OR LOCATE(?, LOWER(email)) > 0)
                   AND (? = '' OR LOWER(SUBSTRING(email, LOCATE('@', email) + 1)) = ?)
                """;
        String column = switch (field) {
            case "name" -> "LOWER(name)";
            case "email" -> "LOWER(email)";
            case "id" -> "id";
            default -> throw new IllegalArgumentException("Invalid sort field");
        };
        String order = " ORDER BY " + column + ("desc".equals(direction) ? " DESC" : " ASC");
        if (!field.equals("id")) {
            order += ", id ASC";
        }

        long total = jdbc.queryForObject("SELECT COUNT(*) " + filter, Long.class, term, term, domain, domain);
        List<Customer> items = jdbc.query("SELECT * " + filter + order + " LIMIT ? OFFSET ?",
                ROW, term, term, domain, domain, size, (long) page * size);
        return new Page(items, total);
    }
}
