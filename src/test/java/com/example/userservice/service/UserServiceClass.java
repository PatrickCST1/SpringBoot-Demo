package com.example.userservice.service;

import com.example.userservice.entity.User;
import com.example.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    @Test
    void register_withNewEmail_shouldSaveAndReturnUser() {
        // Arrange
        String email = "alice@example.com";
        String rawPassword = "password";
        String hashedPassword = "hashed_password";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPassword)).thenReturn(hashedPassword);
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        User result = userService.register("Alice", email, rawPassword, LocalDate.of(1990, 1, 1));

        // Assert
        assertEquals(email, result.getEmail());
        assertEquals(hashedPassword, result.getPasswordHash());
        assertEquals(User.Role.USER, result.getRole());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_withDuplicateEmail_shouldThrowException() {
        // Arrange
        String email = "alice@example.com";
        User existingUser = new User();
        existingUser.setEmail(email);

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                userService.register("Alice", email, "password", LocalDate.of(1990, 1, 1))
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void authenticate_withCorrectPassword_shouldReturnUser() {
        // Arrange
        // Create a fake user with an email and a hashed password
        // Tell userRepository.findByEmail to return that fake user
        // Tell passwordEncoder.matches to return true
        String email = "patrick@example.com";
        String rawPassword = "abcd";
        String hashedPassword = "1234";
        User existingUser = new User();
        existingUser.setEmail(email);
        existingUser.setPasswordHash(hashedPassword);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(rawPassword, hashedPassword)).thenReturn(true);

        // Act
        // Call userService.authenticate with the email and raw password
        // Store the result in an Optional<User>
        Optional<User> result = userService.authenticate(email, rawPassword);

        // Assert
        // Check that the result is present (not empty)
        // Check that the returned user's email matches
        assertTrue(result.isPresent());
        assertEquals(existingUser.getEmail(), result.get().getEmail());

    }

    @Test
    void authenticate_withIncorrectPassword_shouldReturnEmpty() {
        String email = "patrick@example.com";
        String rawPassword = "abcd";
        String hashedPassword = "1234";
        User existingUser = new User();
        existingUser.setEmail(email);
        existingUser.setPasswordHash(hashedPassword);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(rawPassword, hashedPassword)).thenReturn(false);

        Optional<User> result = userService.authenticate(email, rawPassword);

        assertFalse(result.isPresent());
    }

}