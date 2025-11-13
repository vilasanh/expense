package com.sanh.expense;

import com.sanh.expense.dto.request.SignupRequest;
import com.sanh.expense.exception.UserException;
import com.sanh.expense.models.Role;
import com.sanh.expense.models.User;
import com.sanh.expense.repositories.UserRepository;
import com.sanh.expense.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


public class TestUserService {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void UserRegister_Success_UserRole() throws UserException {
        //Arrange
        SignupRequest request = new SignupRequest();
        request.setUsername("test");
        request.setEmail("test@gmail.com");
        request.setPassword("test");
        request.setRole(List.of(Role.USER));

        when(userRepository.existsByUsername("test")).thenReturn(false);
        when(userRepository.existsByEmail("test@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("test")).thenReturn("encodedPassword");

        //Act
        ResponseEntity<?> response = userService.userRegister(request);

        //Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User registered successfully", response.getBody());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testUserRegister_Fail_UsernameExists() throws UserException {
        //Arrange
        SignupRequest request = new SignupRequest();
        request.setUsername("existingUser");
        request.setEmail("test@mail.com");

        when(userRepository.existsByUsername("existingUser")).thenReturn(true);

        //Act
        ResponseEntity<?>response =userService.userRegister(request);

        //Assert
        assertEquals(400,response.getStatusCodeValue());
        assertEquals("User already exists",response.getBody());
        verify(userRepository,never()).save(any(User.class));
    }
    @Test
    void testUserRegister_Fail_EmailExists()throws UserException{
        //Arrange
        SignupRequest request = new SignupRequest();
        request.setUsername("newUser");
        request.setEmail("duplicate@mail.com");

        when(userRepository.existsByUsername("newUser")).thenReturn(false);
        when(userRepository.existsByEmail("duplicate@mail.com")).thenReturn(true);

        //Act
        ResponseEntity<?> response = userService.userRegister(request);

        //Assert
        assertEquals(400,response.getStatusCodeValue());
        assertEquals("Email already exists",response.getBody());
        verify(userRepository,never()).save(any(User.class));
    }
    @Test
    void testUserRegister_Success_AdminRole() throws UserException {
        // Arrange
        SignupRequest request = new SignupRequest();
        request.setUsername("admin");
        request.setEmail("admin@example.com");
        request.setPassword("password");
        request.setRole(List.of(Role.ADMIN));

        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

        // Act
        ResponseEntity<?> response = userService.userRegister(request);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User registered successfully", response.getBody());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testUserRegister_Fail_InvalidRole() {
        // Arrange
        SignupRequest request = new SignupRequest();
        request.setUsername("user");
        request.setEmail("user@example.com");
        request.setPassword("password");
        // role ไม่ใช่ USER หรือ ADMIN
        request.setRole(List.of());

        when(userRepository.existsByUsername("user")).thenReturn(false);
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

        // Act & Assert
        assertThrows(UserException.class, () -> userService.userRegister(request));
        verify(userRepository, never()).save(any(User.class));
    }

}
