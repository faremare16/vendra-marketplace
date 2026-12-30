package com.vendra.backend.service;

import com.vendra.backend.dto.user.UserRequest;
import com.vendra.backend.dto.user.UserResponse;
import com.vendra.backend.entity.User;
import com.vendra.backend.exception.BadRequestException;
import com.vendra.backend.exception.ResourceNotFoundException;
import com.vendra.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ImageUploadService imageUploadService;

    @Transactional(readOnly = true)
    public UserResponse getUserById(long id){
        User user=userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: "+id));

        return mapToUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username){
        User user=userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: "+username));

        return mapToUserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email){
        User user=userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: "+email));

        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest userRequest, String authenticatedUsername){
        User user=userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: "+id));

        User currentUser=userRepository.findByUsername(authenticatedUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found with username: "+authenticatedUsername));

        boolean isOwner=user.getUsername().equals(authenticatedUsername);
        boolean isAdmin=currentUser.getRole()!=null && currentUser.getRole().getName().equals("ADMIN");

        if(!isOwner && !isAdmin){
            throw new AccessDeniedException("You are not authorized to update this profile.");
        }

        if(!user.getUsername().equals(userRequest.username())){
            if(userRepository.existsByUsername(userRequest.username())){
                throw new BadRequestException("Username is already taken");
            }
        }

        if(!user.getEmail().equals(userRequest.email())){
            if(userRepository.existsByEmail(userRequest.email())){
                throw new BadRequestException("Email is already taken");
            }
        }

        String oldAvatarUrl = user.getImageUrl();
        String newAvatarUrl = userRequest.avatarUrl();
        if(oldAvatarUrl!=null && !oldAvatarUrl.isBlank() && !oldAvatarUrl.equals(newAvatarUrl)){
            imageUploadService.deleteImage(oldAvatarUrl, user.getId(), isAdmin);
        }

        user.setUsername(userRequest.username());
        user.setEmail(userRequest.email());
        user.setFirstName(userRequest.firstName());
        user.setLastName(userRequest.lastName());
        user.setPhoneNumber(userRequest.phoneNumber());
        user.setCity(userRequest.city());
        user.setCountry(userRequest.country());
        user.setImageUrl(userRequest.avatarUrl());

        User updatedUser=userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(Long id, String authenticatedUsername) {
        User targetUser=userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: "+id));

        User currentUser=userRepository.findByUsername(authenticatedUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found with username: "+authenticatedUsername));

        boolean isOwner=targetUser.getUsername().equals(authenticatedUsername);
        boolean isAdmin=currentUser.getRole()!=null && currentUser.getRole().getName().equals("ADMIN");

        if(!isOwner && !isAdmin){
            throw new AccessDeniedException("You are not authorized to delete this profile.");
        }

        imageUploadService.deleteImage(targetUser.getImageUrl(), targetUser.getId(), isAdmin);

        userRepository.delete(targetUser);
    }

    private UserResponse mapToUserResponse(User user){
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
                user.getRole() != null ? Set.of(user.getRole().getName()) : Set.of(),
                user.getUserCreatedAt(),
                null
        );
    }
}
