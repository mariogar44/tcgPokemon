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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PortfolioController.class)
@AutoConfigureMockMvc(addFilters = false)
class PortfolioControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockBean private PortfolioService service;

  @Test
  @WithMockUser(username = "1")
  void listPortfolios() throws Exception {
    when(service.list(1L)).thenReturn(List.of(
        new PortfolioResponse(1L, "Vintage", Instant.now())
    ));

    mockMvc.perform(get("/api/portfolios"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(1))
        .andExpect(jsonPath("$[0].name").value("Vintage"));
  }

  @Test
  @WithMockUser(username = "1")
  void createPortfolio() throws Exception {
    when(service.create(any(), eq(1L))).thenReturn(new PortfolioResponse(1L, "Vintage", Instant.now()));

    mockMvc.perform(post("/api/portfolios")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Vintage\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Vintage"));
  }

  @Test
  @WithMockUser(username = "1")
  void updatePortfolio() throws Exception {
    when(service.update(eq(1L), any(), eq(1L))).thenReturn(new PortfolioResponse(1L, "Updated", Instant.now()));

    mockMvc.perform(put("/api/portfolios/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"Updated\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated"));
  }

  @Test
  @WithMockUser(username = "1")
  void deletePortfolio() throws Exception {
    mockMvc.perform(delete("/api/portfolios/1"))
        .andExpect(status().isNoContent());
  }
}
