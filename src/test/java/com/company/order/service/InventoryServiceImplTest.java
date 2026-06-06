package com.company.order.service;

import com.company.order.dto.InventoryResponse;
import com.company.order.dto.InventorySearchRequest;
import com.company.order.entity.Inventory;
import com.company.order.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class InventoryServiceImplTest {

    @Mock
    private InventoryRepository repository;

    @InjectMocks
    private InventoryServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void search_mapsEntitiesToResponses() {
        Inventory inventory = Inventory.builder()
                .id(1L)
                .name("Phone")
                .category("Electronics")
                .price(BigDecimal.valueOf(199.99))
                .stock(10)
                .build();

        when(repository.findAll(org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<com.company.order.entity.Inventory>>any()))
                .thenReturn(List.of(inventory));

        InventorySearchRequest req = new InventorySearchRequest(
                null, null, null, null, null, null, null,
                null, null, null, null, null);

        List<InventoryResponse> results = service.search(req);

        assertThat(results).hasSize(1);
        InventoryResponse resp = results.get(0);
        assertThat(resp.id()).isEqualTo(1L);
        assertThat(resp.name()).isEqualTo("Phone");
        assertThat(resp.category()).isEqualTo("Electronics");
        assertThat(resp.price()).isEqualByComparingTo(BigDecimal.valueOf(199.99));
        assertThat(resp.stock()).isEqualTo(10);
    }
}

