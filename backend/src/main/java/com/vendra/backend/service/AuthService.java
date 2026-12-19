package com.vendra.backend.service;

import com.vendra.backend.dto.auth.LoginRequest;
import com.vendra.backend.dto.auth.RegisterRequest;
import com.vendra.backend.dto.user.UserResponse;
import com.vendra.backend.entity.Role;
import com.vendra.backend.entity.User;
import com.vendra.backend.exception.BadRequestException;
import com.vendra.backend.exception.ResourceNotFoundException;
import com.vendra.backend.repository.RoleRepository;
import com.vendra.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse register(RegisterRequest registerRequest) {
        if(userRepository.existsByEmail(registerRequest.email())) {
            throw new BadRequestException("Email already exists");
        }

        if(userRepository.existsByUsername(registerRequest.username())) {
            throw new BadRequestException("Username already exists");
        }

        User user = new User();
        user.setUsername(registerRequest.username());
        user.setEmail(registerRequest.email());
        user.setFirstName(registerRequest.firstName());
        user.setLastName(registerRequest.lastName());
        user.setPhoneNumber(registerRequest.phoneNumber());
        user.setCity(registerRequest.city());
        user.setCountry(registerRequest.country());
        user.setLastLoginAt(LocalDateTime.now());
        user.setPassword(passwordEncoder.encode(registerRequest.password()));

        Role defaultRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new ResourceNotFoundException("Default role not found"));
        user.setRole(defaultRole);

        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    @Transactional
    public UserResponse login(LoginRequest loginRequest) {
        String identifier = loginRequest.identifier();

        User user=userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new BadRequestException("Invalid username/email password"));

        if(!user.isEnabled()) {
            throw new BadRequestException("User account is not enabled");
        }

        if(!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new BadRequestException("Invalid username/email password");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return mapToUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(this::mapToUserResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneNumber(),
                user.getCity(),
                user.getCountry(),
                user.getImageUrl(),
                user.isEnabled(),
                Set.of(user.getRole().getName()),
                user.getUserCreatedAt()
        );
    }
}
