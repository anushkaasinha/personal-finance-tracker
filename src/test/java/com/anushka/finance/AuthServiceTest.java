package com.anushka.finance;

import com.anushka.finance.dto.AuthResponse;
import com.anushka.finance.dto.RegisterRequest;
import com.anushka.finance.exception.EmailAlreadyExistsException;
import com.anushka.finance.model.User;
import com.anushka.finance.repository.UserRepository;
import com.anushka.finance.security.JwtUtil;
import com.anushka.finance.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtUtil jwtUtil;
    @Mock private UserDetailsService userDetailsService;
    @InjectMocks private AuthService authService;

    private User savedUser;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        savedUser = User.builder()
                .id(1L).name("Anushka").email("anushka@test.com").password("hashed").build();

        userDetails = new org.springframework.security.core.userdetails.User(
                "anushka@test.com", "hashed", Collections.emptyList());
    }

    @Test
    void register_shouldReturnTokenOnSuccess() {
        RegisterRequest req = new RegisterRequest();
        req.setName("Anushka");
        req.setEmail("anushka@test.com");
        req.setPassword("secret123");

        when(userRepository.existsByEmail("anushka@test.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userDetailsService.loadUserByUsername("anushka@test.com")).thenReturn(userDetails);
        when(jwtUtil.generateToken(userDetails)).thenReturn("mock.jwt.token");

        AuthResponse response = authService.register(req);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getEmail()).isEqualTo("anushka@test.com");
        assertThat(response.getName()).isEqualTo("Anushka");
    }

    @Test
    void register_shouldThrowWhenEmailExists() {
        RegisterRequest req = new RegisterRequest();
        req.setName("Anushka");
        req.setEmail("anushka@test.com");
        req.setPassword("secret123");

        when(userRepository.existsByEmail("anushka@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("anushka@test.com");
    }
}
