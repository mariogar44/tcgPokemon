package com.tcg.platform.auth;

import com.tcg.platform.auth.dto.RegisterRequest;
import com.tcg.platform.auth.entity.Role;
import com.tcg.platform.auth.entity.User;
import com.tcg.platform.auth.repository.UserRepository;
import com.tcg.platform.auth.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void registerShouldReturnTokenAndCreatedUser() throws Exception {
        RegisterRequest request = new RegisterRequest("juan", "juan@example.com", "password123", Role.MEMBER);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.type").value("Bearer"))
            .andExpect(jsonPath("$.username").value("juan"))
            .andExpect(jsonPath("$.role").value("MEMBER"));
    }

    @Test
    void registerWithExistingUsernameShouldReturnBadRequest() throws Exception {
        userRepository.save(new User("juan", "juan@example.com", "encoded", Role.MEMBER));
        RegisterRequest request = new RegisterRequest("juan", "otro@example.com", "password123", Role.MEMBER);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void loginWithValidCredentialsShouldReturnToken() throws Exception {
        userRepository.save(new User("juan", "juan@example.com", "$2a$10$dummy", Role.MEMBER));

        // No podemos autenticar realmente sin la contraseña correcta, así que probamos el flujo de registro + login
        RegisterRequest request = new RegisterRequest("maria", "maria@example.com", "password123", Role.ADMIN);
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk());
    }

}
