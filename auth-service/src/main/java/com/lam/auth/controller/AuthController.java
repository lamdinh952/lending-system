package com.lam.auth.controller;

import com.lam.auth.dto.LoginRequest;
import com.lam.auth.dto.LoginResponse;
import com.lam.auth.dto.RegisterRequest;
import com.lam.auth.dto.VerifyOtpRequest;
import com.lam.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("Registered. Please verify OTP.");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verify(@RequestBody VerifyOtpRequest request) {
        authService.verifyOtp(request.getPhone(), request.getOtp());
        return ResponseEntity.ok("User activated");
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new LoginResponse(token));
    }
}