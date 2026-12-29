package com.vendra.backend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp(){
        jwtService=new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L); // 1 hour
    }

    @Test
    void generateToken_shouldReturnValidTokenWithCorrectUsername() {
        UserDetails userDetails = new User("faruk", "password", List.of());

        String token = jwtService.generateToken(userDetails.getUsername());

        assertNotNull(token);
        assertEquals("faruk", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void isTokenValid_shouldReturnFalse_forDifferentUser(){
        UserDetails userDetails=new User("faruk", "password", List.of());
        UserDetails differentUserDetails=new User("differentUser", "password", List.of());

        String token=jwtService.generateToken(userDetails.getUsername());

        assertNotNull(token);
        assertEquals("faruk", jwtService.extractUsername(token));
        assertFalse(jwtService.isTokenValid(token, differentUserDetails));
    }
}
