package com.limadevcoder.task_manager_api.service;

import com.limadevcoder.task_manager_api.domain.enums.Role;
import com.limadevcoder.task_manager_api.domain.model.User;
import com.limadevcoder.task_manager_api.dto.request.LoginRequestDTO;
import com.limadevcoder.task_manager_api.dto.request.RegisterRequestDTO;
import com.limadevcoder.task_manager_api.exception.BusinessException;
import com.limadevcoder.task_manager_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public String register(RegisterRequestDTO request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already in use.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already in use.");
        }

        var user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.JUNIOR)
                .enabled(true)
                .build();

        userRepository.save(user);

        return jwtService.generateToken(user);
    }

    public String login(LoginRequestDTO request) {
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("Invalid credentials."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("Invalid credentials.");
        }

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException("Account is disabled.");
        }

        return jwtService.generateToken(user);
    }
}