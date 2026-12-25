package com.training.customer;

import com.training.customer.dto.CustomerPage;
import com.training.customer.dto.CustomerResponse;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc
class CustomerApplicationTests {
    private static final String URL = "/api/customers";
    private static final String CUSTOMER = """
            {"name":"Anita","email":"anita@example.com"}
            """;

    private final MockMvc mvc;
    private final ObjectMapper mapper;

    @Autowired
    CustomerApplicationTests(MockMvc mvc, ObjectMapper mapper) {
        this.mvc = mvc;
        this.mapper = mapper;
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "?keyword=", "?keyword=a&page=-1", "?keyword=a&size=0",
            "?keyword=a&size=101", "?keyword=a&sort=age,asc", "?keyword=a&sort=name,wrong"})
    void invalidSearchReturnsBadRequest(String query) throws Exception {
        checked(get(URL + "/search" + query), 400);
    }

    @Test
    void searchSortsBeforePagingAndTrimsKeyword() throws Exception {
        var first = anita();
        create("Ravi", "ravi@example.com");
        create("Zoya", "zoya@other.com");
        var result = checked(get(URL + "/search").param("keyword", " EXAMPLE ")
                .param("sort", "name,desc").param("page", "1").param("size", "1"), 200);
        assertThat(data(result, CustomerPage.class)).isEqualTo(new CustomerPage(List.of(first), 1, 1, 2, 2));
    }

    @Test
    void noMatchingCustomerIsAnEmptyPage() throws Exception {
        anita();
        var result = checked(get(URL + "/search").param("keyword", "unknown"), 200);
        assertThat(data(result, CustomerPage.class)).isEqualTo(new CustomerPage(List.of(), 0, 10, 0, 0));
    }

    @Test
    void searchUsesDatabaseAndReturnsPage() throws Exception {
        var customer = create("Lakshman", "first@example.com");
        create("Other", "lakshman@example.com");
        checked(get(URL + "/search").param("keyword", "AKSH").param("size", "1"), 200)
                .andExpect(jsonPath("$.data.items[0].id").value(customer.id()))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @Test
    void applicationStartsAndListsCustomers() throws Exception {
        assertThat(list("")).isEqualTo(new CustomerPage(List.of(), 0, 10, 0, 0));
        var first = anita();
        var second = create("Ravi", "ravi@example.com");
        assertThat(list("")).isEqualTo(new CustomerPage(List.of(first, second), 0, 10, 2, 1));
    }

    @Test
    void createAndRetrieveCustomer() throws Exception {
        var customer = create("  Anita  ", " anita@example.com ");
        assertThat(customer).isEqualTo(new CustomerResponse(customer.id(), "Anita", "anita@example.com"));
        assertThat(fetch(customer.id())).isEqualTo(customer);
    }

    @Test
    void updateCustomer() throws Exception {
        long id = anita().id();
        String updated = """
                {"name":" Ravi ","email":" ravi@example.com "}
                """;
        var response = checked(put(URL + "/" + id).contentType(APPLICATION_JSON).content(updated), 200);
        var expected = new CustomerResponse(id, "Ravi", "ravi@example.com");
        assertThat(data(response, CustomerResponse.class)).isEqualTo(expected);
        assertThat(fetch(id)).isEqualTo(expected);
    }

    @Test
    void deleteCustomer() throws Exception {
        long id = anita().id();
        mvc.perform(delete(URL + "/" + id)).andExpect(status().isNoContent()).andExpect(content().string(""));
        checked(get(URL + "/" + id), 404)
                .andExpect(jsonPath("$.message").value("Customer with ID " + id + " not found"));
        assertThat(list("").items()).isEmpty();
    }

    @Test
    void missingCustomerReturns404() throws Exception {
        String missing = URL + "/99999";
        for (var request : List.of(get(missing), put(missing).contentType(APPLICATION_JSON).content(CUSTOMER),
                delete(missing))) {
            checked(request, 404)
                    .andExpect(jsonPath("$.message").value("Customer with ID 99999 not found"))
                    .andExpect(jsonPath("$.errors").isEmpty());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "-1", "1.5", "9223372036854775808", "0x1", "1 2", " "})
    void invalidIdsFailForAllThreeMethods(String id) throws Exception {
        String path = URL + "/" + id;
        checked(get(path), 400).andExpect(jsonPath("$.errors.id").isNotEmpty());
        checked(put(path).contentType(APPLICATION_JSON).content(CUSTOMER), 400)
                .andExpect(jsonPath("$.errors.id").isNotEmpty());
        checked(delete(path), 400).andExpect(jsonPath("$.errors.id").isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t", "\u2003"})
    void blankName(String name) throws Exception {
        invalidBody(json(name, "valid@example.com"), "name", "Name is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "a@localhost", "a@@example.com", "a b@test.com", "a@.com", "a@example."})
    void invalidEmail(String email) throws Exception {
        invalidBody(json("Anita", email), "email", "Enter a valid email");
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"name\":null,\"email\":null}", "{\"name\":\" \",\"email\":\" \"}"})
    void bothFieldsAreRequired(String body) throws Exception {
        checked(post(URL).contentType(APPLICATION_JSON).content(body), 400)
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").value("Name is required"))
                .andExpect(jsonPath("$.errors.email").value("Email is required"));
        assertThat(list("").items()).isEmpty();
    }

    @Test
    void missingEmail() throws Exception {
        invalidBody("{\"name\":\"Anita\"}", "email", "Email is required");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "null", "{", "[]", "{\"name\":{},\"email\":\"a@x.com\"}",
            "{\"name\":2,\"email\":\"a@x.com\"}", "{\"name\":true,\"email\":\"a@x.com\"}",
            "{\"name\":\"Ana\",\"email\":\"a@x.com\"} {}"})
    void unreadableOrMissingBody(String body) throws Exception {
        checked(post(URL).contentType(APPLICATION_JSON).content(body), 400)
                .andExpect(jsonPath("$.errors").isEmpty());
        assertThat(list("").items()).isEmpty();
    }

    @Test
    void invalidUpdateLeavesOriginalIntact() throws Exception {
        var original = anita();
        String path = URL + "/" + original.id();
        checked(put(path).contentType(APPLICATION_JSON).content(json("Changed", "x@local")), 400)
                .andExpect(jsonPath("$.errors.email").value("Enter a valid email"));
        checked(put(path).contentType(APPLICATION_JSON).content(json("", "new@example.com")), 400)
                .andExpect(jsonPath("$.errors.name").value("Name is required"));
        checked(put(path).contentType(APPLICATION_JSON), 400);
        checked(put(path).contentType(APPLICATION_JSON).content("{"), 400);
        assertThat(fetch(original.id())).isEqualTo(original);
    }

    @ParameterizedTest
    @CsvSource({"page,-1", "page,abc", "page,2147483648", "page,''", "size,0", "size,-1", "size,101",
            "size,1.5", "size,''", "sortBy,address", "sortBy,''", "direction,up", "direction,''"})
    void invalidListParameters(String field, String value) throws Exception {
        checked(get(URL).param(field, value), 400).andExpect(jsonPath("$.errors." + field).isNotEmpty());
    }

    @Test
    void searchByNameOrEmailAndFilterExactDomain() throws Exception {
        var a = create("Lakshman", "one@Gmail.com");
        var b = create("Lakshmi", "two@sub.gmail.com");
        var c = create("Anita", "laksh@example.com");
        var d = create("Ravi", "four@gmail.com");
        create("Rakesh", "five@notgmail.com");
        assertThat(list("?search=LAKSH").items()).containsExactly(a, b, c);
        assertThat(list("?search=ONE@G").items()).containsExactly(a);
        assertThat(list("?domain=GMAIL.com").items()).containsExactly(a, d);
        var combined = checked(get(URL).param("search", " LakSH ").param("domain", " Gmail.COM "), 200);
        assertThat(data(combined, CustomerPage.class)).isEqualTo(new CustomerPage(List.of(a), 0, 10, 1, 1));
        assertThat(list("?search=nobody")).isEqualTo(new CustomerPage(List.of(), 0, 10, 0, 0));
    }

    @Test
    void sortAllFieldsInBothDirections() throws Exception {
        var a = create("zara", "b@example.com");
        var b = create("Anita", "Z@example.com");
        var c = create("bob", "a@example.com");
        assertThat(list("?sortBy=id&direction=asc").items()).containsExactly(a, b, c);
        assertThat(list("?sortBy=id&direction=desc").items()).containsExactly(c, b, a);
        assertThat(list("?sortBy=name&direction=asc").items()).containsExactly(b, c, a);
        assertThat(list("?sortBy=name&direction=desc").items()).containsExactly(a, c, b);
        assertThat(list("?sortBy=email&direction=asc").items()).containsExactly(c, a, b);
        assertThat(list("?sortBy=email&direction=desc").items()).containsExactly(b, a, c);
    }

    @ParameterizedTest
    @ValueSource(strings = {"name", "email"})
    void identicalKeysProduceStableDisjointPages(String field) throws Exception {
        var a = anita();
        var b = anita();
        var c = anita();
        var d = anita();
        var e = anita();
        String query = "?size=2&sortBy=" + field + "&direction=desc&page=";
        CustomerPage first = list(query + 0);
        assertThat(first).isEqualTo(new CustomerPage(List.of(a, b), 0, 2, 5, 3));
        for (int i = 0; i < 3; i++) {
            assertThat(list(query + 0)).isEqualTo(first);
        }
        CustomerPage second = list(query + 1);
        assertThat(second.items()).containsExactly(c, d).doesNotContainAnyElementsOf(first.items());
        assertThat(list(query + 2)).isEqualTo(new CustomerPage(List.of(e), 2, 2, 5, 3));
        assertThat(list(query + 3)).isEqualTo(new CustomerPage(List.of(), 3, 2, 5, 3));
        assertThat(list("?page=2147483647&size=100"))
                .isEqualTo(new CustomerPage(List.of(), Integer.MAX_VALUE, 100, 5, 1));
    }

    @Test
    void searchAndDomainAndSortPrecedePagination() throws Exception {
        create("Test", "ignored@other.com");
        create("No match", "ignored@target.com");
        var z = create("Test Z", "z@target.com");
        var a = create("Test A", "a@target.com");
        String query = "?search=test&domain=target.com&size=1&sortBy=name&page=";
        assertThat(list(query + 0)).isEqualTo(new CustomerPage(List.of(a), 0, 1, 2, 2));
        assertThat(list(query + 1)).isEqualTo(new CustomerPage(List.of(z), 1, 1, 2, 2));
    }

    private ResultActions checked(RequestBuilder request, int expected) throws Exception {
        ResultActions result = mvc.perform(request)
                .andExpect(status().is(expected))
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(expected))
                .andExpect(jsonPath("$.success").value(expected < 400))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.errors").isMap())
                .andExpect(jsonPath("$.trace").doesNotExist())
                .andExpect(jsonPath("$.exception").doesNotExist());
        if (expected >= 400) {
            return result.andExpect(jsonPath("$.data").value(nullValue()));
        }
        return result.andExpect(jsonPath("$.data").isMap()).andExpect(jsonPath("$.errors").isEmpty());
    }

    private <T> T data(ResultActions result, Class<T> type) throws Exception {
        String body = result.andReturn().getResponse().getContentAsString();
        return mapper.treeToValue(mapper.readTree(body).get("data"), type);
    }

    private CustomerPage list(String query) throws Exception {
        var result = checked(get(URL + query), 200).andExpect(jsonPath("$.data.items").isArray());
        return data(result, CustomerPage.class);
    }

    private CustomerResponse fetch(long id) throws Exception {
        return data(checked(get(URL + "/" + id), 200), CustomerResponse.class);
    }

    private CustomerResponse anita() throws Exception {
        return create("Anita", "anita@example.com");
    }

    private CustomerResponse create(String name, String email) throws Exception {
        var result = checked(post(URL).contentType(APPLICATION_JSON).content(json(name, email)), 201)
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.name").value(name.strip()))
                .andExpect(jsonPath("$.data.email").value(email.strip()));
        return data(result, CustomerResponse.class);
    }

    private String json(String name, String email) {
        return mapper.writeValueAsString(Map.of("name", name, "email", email));
    }

    private void invalidBody(String body, String field, String message) throws Exception {
        checked(post(URL).contentType(APPLICATION_JSON).content(body), 400)
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors." + field).value(message));
        assertThat(list("").items()).isEmpty();
    }
}
