package com.vendra.backend.service;

import com.vendra.backend.entity.Role;
import com.vendra.backend.entity.User;
import com.vendra.backend.exception.ResourceNotFoundException;
import com.vendra.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private  ImageUploadService imageUploadService;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_shouldThrowNotFoundException_whenUserDoesNotExist() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(999L));
    }

    @Test
    void deleteUser_shouldThrowBadRequest_whenUserIsAdmin(){
        User owner=User.builder().id(1L).username("faruk").build();

        Role adminRole=Role.builder().id(1L).name("ADMIN").build();
        User adminUser=User.builder().id(2L).username("admin").role(adminRole).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));

        userService.deleteUser(1L, "admin");

        verify(userRepository, times(1)).delete(owner);
    }

    @Test
    void deleteUser_shouldDelete_whenUserIsOwner(){
        User owner=User.builder().id(1L).username("faruk").build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(userRepository.findByUsername("faruk")).thenReturn(Optional.of(owner));

        userService.deleteUser(1L, "faruk");

        verify(userRepository, times(1)).delete(owner);
    }

    @Test
    void deleteUser_shouldThrowBadRequest_whenUserIsNeitherOwnerNorAdmin() {
        User owner = User.builder().id(1L).username("faruk").build();
        Role userRole = Role.builder().id(2L).name("USER").build();
        User otherUser = User.builder().id(2L).username("someUser").role(userRole).build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(userRepository.findByUsername("someUser")).thenReturn(Optional.of(otherUser));

        assertThrows(AccessDeniedException.class, () -> userService.deleteUser(1L, "someUser"));
        verify(userRepository, never()).delete(any());
        verify(imageUploadService, never()).deleteImage(anyString(), anyLong(), anyBoolean());
    }
}
