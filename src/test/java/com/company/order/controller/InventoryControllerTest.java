package com.company.order.controller;

import com.company.order.dto.InventoryResponse;
import com.company.order.service.InventoryService;
import com.company.order.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = InventoryController.class)
@Import(GlobalExceptionHandler.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private InventoryService inventoryService;

    @Test
    void search_returnsResults() throws Exception {
        InventoryResponse r = new InventoryResponse(1L, "Phone", "Electronics", BigDecimal.valueOf(99.99), 5);
        when(inventoryService.search(org.mockito.ArgumentMatchers.any()))
                .thenReturn(List.of(r));

        mvc.perform(get("/api/v1/inventories")
                        .param("name", "phone")
                        .param("minPrice", "10")
                        .param("maxPrice", "200")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Phone"))
                .andExpect(jsonPath("$[0].category").value("Electronics"));
    }

    @Test
    void search_minPriceGreaterThanMax_throwsBadRequest() throws Exception {
        mvc.perform(get("/api/v1/inventories")
                        .param("minPrice", "200")
                        .param("maxPrice", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("minPrice must be less than or equal to maxPrice"));
    }

    @Test
    void search_manufacturingAfterExpiry_throwsBadRequest() throws Exception {

        mvc.perform(get("/api/v1/inventories")
                        .param("manufacturingDate", "2025-01-02")
                        .param("expiryDate", "2024-01-01")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("expiryDate must be in the future"));
    }
}

