package com.limadevcoder.task_manager_api.controller;

import com.limadevcoder.task_manager_api.dto.request.LoginRequestDTO;
import com.limadevcoder.task_manager_api.dto.request.RegisterRequestDTO;
import com.limadevcoder.task_manager_api.dto.response.AuthResponseDTO;
import com.limadevcoder.task_manager_api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        var token = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponseDTO(token));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        var token = authService.login(request);
        return ResponseEntity.ok(new AuthResponseDTO(token));
    }
}