package com.ats.service;

import com.ats.dto.auth.AuthResponse;
import com.ats.dto.auth.RegisterRequest;
import com.ats.entity.Candidate;
import com.ats.entity.User;
import com.ats.entity.enums.Role;
import com.ats.exception.BadRequestException;
import com.ats.exception.DuplicateResourceException;
import com.ats.mapper.AtsMapper;
import com.ats.repository.CandidateRepository;
import com.ats.repository.RecruiterRepository;
import com.ats.repository.UserRepository;
import com.ats.security.JwtService;
import com.ats.security.TokenBlacklistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private CandidateRepository candidateRepository;
    @Mock private RecruiterRepository recruiterRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private TokenBlacklistService tokenBlacklistService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository, candidateRepository, recruiterRepository,
                passwordEncoder, authenticationManager, jwtService,
                tokenBlacklistService, new AtsMapper()
        );
    }

    @Test
    void blocksSelfRegistrationAsAdmin() {
        RegisterRequest req = new RegisterRequest(
                "Hacker", "admin@test.com", "StrongPass123", Role.ADMIN,
                null, null, null, null, null
        );
        assertThrows(BadRequestException.class, () -> authService.register(req));
    }

    @Test
    void rejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("jane@test.com")).thenReturn(true);
        RegisterRequest req = new RegisterRequest(
                "Jane", "jane@test.com", "StrongPass123", Role.CANDIDATE,
                null, null, null, null, null
        );
        assertThrows(DuplicateResourceException.class, () -> authService.register(req));
    }

    @Test
    void registersCandidateWithHashedPasswordAndToken() {
        RegisterRequest req = new RegisterRequest(
                "Jane Doe", "jane@test.com", "StrongPass123", Role.CANDIDATE,
                null, null, null, "9999999999", "Bengaluru"
        );
        when(userRepository.existsByEmailIgnoreCase("jane@test.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });
        when(candidateRepository.save(any(Candidate.class))).thenAnswer(inv -> {
            Candidate c = inv.getArgument(0);
            c.setId(15L);
            return c;
        });
        when(jwtService.generateToken(any())).thenReturn("mock-jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        AuthResponse res = authService.register(req);

        assertEquals("mock-jwt-token", res.accessToken());
        assertEquals("Bearer", res.tokenType());
        assertEquals(Role.CANDIDATE, res.user().role());
        assertEquals(15L, res.user().candidateId());
        verify(passwordEncoder).encode("StrongPass123");
    }
}
