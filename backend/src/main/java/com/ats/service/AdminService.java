package com.ats.service;

import com.ats.dto.auth.UserResponse;
import com.ats.dto.common.PageResponse;
import com.ats.entity.User;
import com.ats.entity.enums.Role;
import com.ats.exception.BadRequestException;
import com.ats.exception.ResourceNotFoundException;
import com.ats.repository.UserRepository;
import com.ats.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final AuthService authService;

    public AdminService(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listUsers(Role role, Pageable pageable) {
        Page<User> page = (role == null)
                ? userRepository.findAll(pageable)
                : userRepository.findByRole(role, pageable);
        return PageResponse.from(page, authService::buildUserResponse);
    }

    @Transactional
    public UserResponse setUserActiveStatus(Long userId, boolean active, UserPrincipal currentAdmin) {
        if (currentAdmin.getId().equals(userId) && !active) {
            throw new BadRequestException("Administrators cannot deactivate their own account");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setActive(active);
        user = userRepository.save(user);
        return authService.buildUserResponse(user);
    }
}
