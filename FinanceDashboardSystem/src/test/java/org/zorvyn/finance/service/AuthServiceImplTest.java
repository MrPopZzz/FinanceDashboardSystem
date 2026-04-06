package org.zorvyn.finance.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.zorvyn.finance.domain.Role;
import org.zorvyn.finance.dto.request.LoginRequest;
import org.zorvyn.finance.dto.request.RegisterRequest;
import org.zorvyn.finance.dto.response.AuthResponse;
import org.zorvyn.finance.dto.response.UserResponse;
import org.zorvyn.finance.entity.User;
import org.zorvyn.finance.exception.DuplicateEmailException;
import org.zorvyn.finance.mapper.UserMapper;
import org.zorvyn.finance.repository.UserRepository;
import org.zorvyn.finance.security.JwtUtil;
import org.zorvyn.finance.service.impl.AuthServiceImpl;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock 
    private AuthenticationManager authenticationManager;
    
    @Mock 
    private UserRepository userRepository;
    
    @Mock 
    private PasswordEncoder passwordEncoder;
    
    @Mock 
    private JwtUtil jwtUtil;
    
    @Mock 
    private UserMapper userMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    private User mockUser;
    private LoginRequest loginRequest;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        mockUser = User.builder()
                .id(1L)
                .fullName("Sayan C")
                .email("sayan@gmail.com")
                .password("encodedPassword")
                .role(Role.ADMIN)
                .active(true)
                .build();

        loginRequest = new LoginRequest();
        loginRequest.setEmail("sayan@gmail.com");
        loginRequest.setPassword("sayan123");

        registerRequest = new RegisterRequest();
        registerRequest.setFullName("Sayan C");
        registerRequest.setEmail("sayan@gmail.com");
        registerRequest.setPassword("sayan123");
        registerRequest.setRole(Role.ADMIN);
    }

    // Login tests
    @Test
    void loginWithValidCredentialsReturnsAuthResponse() {
        when(authenticationManager.authenticate(any()))
                .thenReturn(null); // authenticate() returns Authentication,
                                   // we don't use the return value
        when(userRepository.findByEmail("sayan@gmail.com"))
                .thenReturn(Optional.of(mockUser));
        when(jwtUtil.generateToken(mockUser))
                .thenReturn("mocked.jwt.token");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mocked.jwt.token");
        assertThat(response.getEmail()).isEqualTo("sayan@gmail.com");
        assertThat(response.getRole()).isEqualTo("ADMIN");
        assertThat(response.getFullName()).isEqualTo("Sayan C");

        verify(authenticationManager, times(1)).authenticate(
                any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, times(1)).generateToken(mockUser);
    }

    @Test
    void loginWithInvalidCredentialsThrowsBadCredentialsException() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BadCredentialsException.class);

        // User repo should never be reached if authentication fails
        verify(userRepository, never()).findByEmail(any());
    }

    // Register tests
    @Test
    void registerWithNewEmailReturnsUserResponse() {
        when(userRepository.existsByEmail("sayan@gmail.com"))
                .thenReturn(false);
        when(passwordEncoder.encode("sayan123"))
                .thenReturn("encodedPassword");
        when(userRepository.save(any(User.class)))
                .thenReturn(mockUser);

        UserResponse expectedResponse = UserResponse.builder()
                .id(1L)
                .fullName("Sayan C")
                .email("sayan@gmail.com")
                .role(Role.ADMIN)
                .active(true)
                .build();
        when(userMapper.toResponse(mockUser))
                .thenReturn(expectedResponse);

        UserResponse response = authService.register(registerRequest);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("sayan@gmail.com");
        assertThat(response.getRole()).isEqualTo(Role.ADMIN);

        verify(passwordEncoder, times(1)).encode("sayan123");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerWithDuplicateEmailThrowsDuplicateEmailException() {
        when(userRepository.existsByEmail("sayan@gmail.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("sayan@gmail.com");

        // Save should never be called if email already exists
        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void registerEncodesPasswordBeforeSaving() {
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode("sayan123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(mockUser);
        when(userMapper.toResponse(any())).thenReturn(mock(UserResponse.class));

        authService.register(registerRequest);

        // Capture what was actually saved and verify raw password was NOT stored
        verify(userRepository).save(argThat(user ->
                !user.getPassword().equals("sayan123") &&
                 user.getPassword().equals("encodedPassword")
        ));
    }
}
