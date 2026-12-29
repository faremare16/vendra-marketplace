package com.vendra.backend.controller;

import com.vendra.backend.dto.auth.AuthResponse;
import com.vendra.backend.dto.auth.RegisterRequest;
import com.vendra.backend.dto.user.UserResponse;
import com.vendra.backend.security.JwtAuthenticationFilter;
import com.vendra.backend.security.JwtService;
import com.vendra.backend.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class) // turns on just controller+validation+global exception handling, but not security filters
@AutoConfigureMockMvc(addFilters = false) // disables security filters for testing purposes
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc; // simulates HTTP requests to the controller without starting a server

    @Autowired
    private ObjectMapper objectMapper; // used for converting Java objects to JSON

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void register_shouldReturn201_whenValidRequest() throws Exception {
        RegisterRequest request=new RegisterRequest(
                "faruk", "faruk@vendra-ap.me", "123456",
                "Faruk", "Mirojević", null, "Sarajevo", "Bosnia and Herzegovina", null
        );

        UserResponse userResponse = new UserResponse(
                1L, "faruk", "faruk@vendra-ap.me", "Faruk", "Mirojević",
                null, "Sarajevo", "Bosnia and Herzegovina", null, true, Set.of("USER"),
                null, null
        );

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(new AuthResponse("fake-jwt", "Bearer", userResponse));

        mockMvc.perform(post("/api/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("fake-jwt"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.username").value("faruk"));
    }

    @Test
    void register_shouldReturn400_whenEmailIsInvalidAndPasswordTooShort() throws Exception{

        RegisterRequest invalidRequest = new RegisterRequest(
                "faruk", "los-email", "123",
                null, null, null, null, null, null
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fields.email").exists())
                .andExpect(jsonPath("$.fields.password").exists());
    }
}
