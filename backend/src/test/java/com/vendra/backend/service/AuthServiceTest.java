package com.vendra.backend.service;

import com.vendra.backend.dto.auth.AuthResponse;
import com.vendra.backend.dto.auth.LoginRequest;
import com.vendra.backend.dto.auth.RegisterRequest;
import com.vendra.backend.entity.Role;
import com.vendra.backend.entity.User;
import com.vendra.backend.exception.BadRequestException;
import com.vendra.backend.repository.RoleRepository;
import com.vendra.backend.repository.UserRepository;
import com.vendra.backend.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldReturnAuthResponse_whenValidRequest() {
        RegisterRequest registerRequest = new RegisterRequest(
                "faruk",
                "faruk@vendra-app.me",
                "123456",
                "Faruk",
                "Mirojević",
                null,
                "Sarajevo",
                "Bosnia and Herzegovina",
                null
        );

        Role userRole = Role.builder().id(1L).name("USER").build();

        User savedUser = User.builder()
                .id(1L)
                .username(registerRequest.username())
                .email(registerRequest.email())
                .password("encodedPassword")
                .role(userRole)
                .enabled(true)
                .build();

        when(userRepository.existsByEmail("faruk@vendra-app.me")).thenReturn(false);
        when(userRepository.existsByUsername("faruk")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encoded-pass");
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken("faruk")).thenReturn("fake-jwt-token");

        AuthResponse authResponse = authService.register(registerRequest);

        assertEquals("fake-jwt-token", authResponse.token());
        assertEquals("Bearer", authResponse.tokenType());
        assertEquals("faruk", authResponse.user().username());

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void register_shouldThrowException_whenEmailAlreadyExists() {
        RegisterRequest registerRequest = new RegisterRequest(
                "faruk",
                "taken@gmail.com",
                "123456",
                null,
                null,
                null,
                null,
                null,
                null
        );

        when(userRepository.existsByEmail("taken@gmail.com")).thenReturn(true);

        BadRequestException ex = assertThrows(
                BadRequestException.class, () -> authService.register(registerRequest)
        );

        assertEquals("Email already exists", ex.getMessage());

        verify(userRepository, never()).save(any());

    }

    @Test
    void login_shouldReturnAuthResponse_whenPasswordIsWrong() {
        LoginRequest loginRequest = new LoginRequest(
                "faruk",
                "wrong-password"
        );

        User user = User.builder()
                .id(1L)
                .username("faruk")
                .password("encoded-password")
                .enabled(true)
                .build();

        when(userRepository.findByUsername("faruk")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        BadRequestException ex = assertThrows(
                BadRequestException.class, () -> authService.login(loginRequest)
        );

        assertEquals("Invalid username/email password", ex.getMessage());

        verify(jwtService, never()).generateToken(any());
    }
}
