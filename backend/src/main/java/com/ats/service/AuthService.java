package com.ats.service;

import com.ats.dto.auth.AuthResponse;
import com.ats.dto.auth.LoginRequest;
import com.ats.dto.auth.RegisterRequest;
import com.ats.dto.auth.UserResponse;
import com.ats.entity.Candidate;
import com.ats.entity.Recruiter;
import com.ats.entity.User;
import com.ats.entity.enums.Role;
import com.ats.exception.BadRequestException;
import com.ats.exception.DuplicateResourceException;
import com.ats.exception.ResourceNotFoundException;
import com.ats.mapper.AtsMapper;
import com.ats.repository.CandidateRepository;
import com.ats.repository.RecruiterRepository;
import com.ats.repository.UserRepository;
import com.ats.security.JwtService;
import com.ats.security.TokenBlacklistService;
import com.ats.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final CandidateRepository candidateRepository;
    private final RecruiterRepository recruiterRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;
    private final AtsMapper mapper;

    public AuthService(
            UserRepository userRepository,
            CandidateRepository candidateRepository,
            RecruiterRepository recruiterRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            TokenBlacklistService tokenBlacklistService,
            AtsMapper mapper
    ) {
        this.userRepository = userRepository;
        this.candidateRepository = candidateRepository;
        this.recruiterRepository = recruiterRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (request.role() == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be self-registered");
        }
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        if (request.role() == Role.RECRUITER &&
                (request.companyName() == null || request.companyName().isBlank())) {
            throw new BadRequestException("Company name is required for recruiter registration");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);
        user = userRepository.save(user);

        Candidate candidate = null;
        Recruiter recruiter = null;

        if (request.role() == Role.CANDIDATE) {
            candidate = new Candidate();
            candidate.setUser(user);
            candidate.setPhone(request.phone());
            candidate.setLocation(request.location());
            candidate = candidateRepository.save(candidate);
        } else if (request.role() == Role.RECRUITER) {
            recruiter = new Recruiter();
            recruiter.setUser(user);
            recruiter.setCompanyName(request.companyName().trim());
            recruiter.setDepartment(request.department());
            recruiter.setDesignation(request.designation());
            recruiter.setPhone(request.phone());
            recruiter = recruiterRepository.save(recruiter);
        }

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal);
        log.info("Registered new {} user: {}", user.getRole(), user.getEmail());

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                mapper.toUserResponse(user, candidate, recruiter)
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().trim().toLowerCase(),
                        request.password()
                )
        );

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtService.generateToken(principal);
        log.debug("User logged in: {}", user.getEmail());

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                buildUserResponse(user)
        );
    }

    public void logout(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7).trim();
            try {
                Instant expiry = jwtService.extractExpiration(token);
                tokenBlacklistService.revoke(token, expiry);
            } catch (Exception ex) {
                log.debug("Logout called with invalid/expired token");
            }
        }
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return buildUserResponse(user);
    }

    public UserResponse buildUserResponse(User user) {
        Candidate candidate = user.getRole() == Role.CANDIDATE
                ? candidateRepository.findByUserId(user.getId()).orElse(null)
                : null;
        Recruiter recruiter = user.getRole() == Role.RECRUITER
                ? recruiterRepository.findByUserId(user.getId()).orElse(null)
                : null;
        return mapper.toUserResponse(user, candidate, recruiter);
    }
}
