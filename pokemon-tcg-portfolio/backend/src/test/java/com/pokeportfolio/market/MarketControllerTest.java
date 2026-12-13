package com.pokeportfolio.market;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MarketController.class)
@AutoConfigureMockMvc(addFilters = false)
class MarketControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockBean private TcgCollectorsClient client;

  @Test
  void getSales() throws Exception {
    when(client.latestSales("base1-4")).thenReturn(List.of(
        new MarketSale("base1-4", new BigDecimal("285.50"), "EUR", "tcgcollectors")
    ));

    mockMvc.perform(get("/api/market/sales/base1-4"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].cardId").value("base1-4"))
        .andExpect(jsonPath("$[0].price").value(285.50));
  }
}
