package com.pokeportfolio.portfolio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PortfolioCardController.class)
@AutoConfigureMockMvc(addFilters = false)
class PortfolioCardControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockBean private PortfolioCardService service;

  @Test
  @WithMockUser(username = "1")
  void addCard() throws Exception {
    when(service.addCard(eq(1L), eq("base1-4"), eq(1), eq(1L)))
        .thenReturn(new PortfolioCardResponse(1L, "base1-4", 1, Instant.now()));

    mockMvc.perform(post("/api/portfolios/1/cards")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"cardId\":\"base1-4\",\"quantity\":1}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.cardId").value("base1-4"));
  }

  @Test
  @WithMockUser(username = "1")
  void listCards() throws Exception {
    when(service.listCards(eq(1L), eq(1L))).thenReturn(List.of(
        new PortfolioCardResponse(1L, "base1-4", 1, Instant.now())
    ));

    mockMvc.perform(get("/api/portfolios/1/cards"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].cardId").value("base1-4"));
  }

  @Test
  @WithMockUser(username = "1")
  void removeCard() throws Exception {
    mockMvc.perform(delete("/api/portfolios/1/cards/base1-4"))
        .andExpect(status().isNoContent());
  }
}
