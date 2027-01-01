package com.vendra.backend.controller;

import com.vendra.backend.entity.User;
import com.vendra.backend.repository.UserRepository;
import com.vendra.backend.service.ImageUploadService;
import com.vendra.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/upload")
public class UploadController {
    private final ImageUploadService imageUploadService;
    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping("/image")
    public ResponseEntity<Map<String, String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "listings") String folder,
            Authentication authentication) {
        String username = authentication.getName();
        User currentUser=userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));

        String imageUrl = imageUploadService.uploadImage(file, folder, currentUser.getId());
        return ResponseEntity.ok(Map.of("url", imageUrl));
    }
}