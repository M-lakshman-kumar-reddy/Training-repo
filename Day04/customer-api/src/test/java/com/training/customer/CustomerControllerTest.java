package com.training.customer;

import com.training.customer.controller.CustomerController;
import com.training.customer.dto.CustomerPage;
import com.training.customer.dto.CustomerResponse;
import com.training.customer.exception.InvalidParameterException;
import com.training.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {
    private static final String URL = "/api/customers/search";
    @Autowired MockMvc mvc;
    @MockitoBean CustomerService service;

    @Test
    void returnsSortedPage() throws Exception {
        var item = new CustomerResponse(5L, "Ravi", "ravi@example.com");
        when(service.search("rav", 1, 1, "name,desc"))
                .thenReturn(new CustomerPage(List.of(item), 1, 1, 2, 2));

        mvc.perform(get(URL).param("keyword", "rav").param("page", "1")
                        .param("size", "1").param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.items[0].name").value("Ravi"))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @Test
    void emptyPageIsSuccessful() throws Exception {
        when(service.search("none", 0, 10, null)).thenReturn(new CustomerPage(List.of(), 0, 10, 0, 0));
        mvc.perform(get(URL).param("keyword", "none"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.items").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    void adviceMapsKeywordErrors(String keyword) throws Exception {
        when(service.search(keyword, 0, 10, null))
                .thenThrow(new InvalidParameterException("keyword", "Enter a search keyword"));
        var request = get(URL);
        if (keyword != null) {
            request.param("keyword", keyword);
        }
        mvc.perform(request).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.keyword").exists());
    }

    @ParameterizedTest
    @ValueSource(strings = {"page", "size"})
    void invalidNumberStopsBeforeService(String field) throws Exception {
        mvc.perform(get(URL).param("keyword", "a").param(field, "abc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors." + field).exists());
        verifyNoInteractions(service);
    }
}
