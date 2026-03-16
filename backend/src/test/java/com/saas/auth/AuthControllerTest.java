package com.saas.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.auth.dto.AuthRequest;
import com.saas.auth.dto.RegisterRequest;
import com.saas.auth.entity.User;
import com.saas.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void register_WithValidData_ShouldCreateUser() throws Exception {
        RegisterRequest request = new RegisterRequest(
            "test@example.com",
            "Password123!",
            "John",
            "Doe",
            null
        );

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.user.email").value("test@example.com"));
    }

    @Test
    void register_WithExistingEmail_ShouldFail() throws Exception {
        User existing = new User();
        existing.setEmail("existing@example.com");
        existing.setPasswordHash(passwordEncoder.encode("password"));
        userRepository.save(existing);

        RegisterRequest request = new RegisterRequest(
            "existing@example.com",
            "Password123!",
            "John",
            "Doe",
            null
        );

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void login_WithValidCredentials_ShouldReturnToken() throws Exception {
        User user = new User();
        user.setEmail("login@example.com");
        user.setPasswordHash(passwordEncoder.encode("Password123!"));
        userRepository.save(user);

        AuthRequest request = new AuthRequest("login@example.com", "Password123!");

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").exists());
    }

    @Test
    void login_WithInvalidPassword_ShouldFail() throws Exception {
        User user = new User();
        user.setEmail("wrong@example.com");
        user.setPasswordHash(passwordEncoder.encode("CorrectPassword"));
        userRepository.save(user);

        AuthRequest request = new AuthRequest("wrong@example.com", "WrongPassword");

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnauthorized());
    }
}

