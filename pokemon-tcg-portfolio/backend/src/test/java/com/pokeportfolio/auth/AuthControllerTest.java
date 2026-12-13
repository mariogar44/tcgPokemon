package com.pokeportfolio.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockBean private AppUserRepository users;
  @MockBean private org.springframework.security.crypto.password.PasswordEncoder encoder;
  @MockBean private JwtService jwt;

  @Test
  void registerSuccess() throws Exception {
    when(users.existsByEmailIgnoreCase("user@test.com")).thenReturn(false);
    when(encoder.encode("password123")).thenReturn("hash");
    when(users.save(any())).thenAnswer(inv -> {
      AppUser u = inv.getArgument(0);
      return new AppUser("user@test.com", "hash");
    });
    when(jwt.issue(any())).thenReturn("token");

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"user@test.com\",\"password\":\"password123\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.token").value("token"));
  }

  @Test
  void registerDuplicateEmail() throws Exception {
    when(users.existsByEmailIgnoreCase("user@test.com")).thenReturn(true);

    mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"user@test.com\",\"password\":\"password123\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void loginSuccess() throws Exception {
    when(users.findByEmailIgnoreCase("user@test.com"))
        .thenReturn(java.util.Optional.of(new AppUser("user@test.com", "hash")));
    when(encoder.matches("password123", "hash")).thenReturn(true);
    when(jwt.issue(any())).thenReturn("token");

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"user@test.com\",\"password\":\"password123\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").value("token"));
  }

  @Test
  void loginInvalidCredentials() throws Exception {
    when(users.findByEmailIgnoreCase("user@test.com"))
        .thenReturn(java.util.Optional.of(new AppUser("user@test.com", "hash")));
    when(encoder.matches("wrongpassword", "hash")).thenReturn(false);

    mockMvc.perform(post("/api/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"user@test.com\",\"password\":\"wrongpassword\"}"))
        .andExpect(status().isUnauthorized());
  }
}
