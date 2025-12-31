package com.asmaa.services;

import com.asmaa.entities.User;
import com.asmaa.entities.enums.UserRole;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("test@test.com");
        user.setNom("Test");
        user.setPrenom("User");
        user.setPassword("$2a$10$encodedPassword");
        user.setRole(UserRole.CLIENT);
        user.setActif(true);
    }

    @Test
    void testRegisterUser_Success() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        User registered = userService.registerUser("Test", "User", "test@test.com", "password123", UserRole.CLIENT);

        // Then
        assertNotNull(registered);
        verify(userRepository, times(1)).existsByEmail("test@test.com");
        verify(passwordEncoder, times(1)).encode("password123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterUser_EmailAlreadyExists() {
        // Given
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userService.registerUser("Test", "User", "test@test.com", "password123", UserRole.CLIENT);
        });
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testFindByEmail_Success() {
        // Given
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));

        // When
        User found = userService.findByEmail("test@test.com");

        // Then
        assertNotNull(found);
        assertEquals("test@test.com", found.getEmail());
    }

    @Test
    void testFindByEmail_NotFound() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userService.findByEmail("notfound@test.com");
        });
    }

    @Test
    void testAuthenticate_Success() {
        // Given
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", user.getPassword())).thenReturn(true);

        // When
        User authenticated = userService.authenticate("test@test.com", "password123");

        // Then
        assertNotNull(authenticated);
        assertEquals("test@test.com", authenticated.getEmail());
    }

    @Test
    void testAuthenticate_WrongPassword() {
        // Given
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", user.getPassword())).thenReturn(false);

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            userService.authenticate("test@test.com", "wrongpassword");
        });
    }

    @Test
    void testUpdateProfile_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        User updated = userService.updateProfile(1L, "NewName", "NewFirstName", "123456789");

        // Then
        assertNotNull(updated);
        verify(userRepository, times(1)).save(any(User.class));
    }
}

