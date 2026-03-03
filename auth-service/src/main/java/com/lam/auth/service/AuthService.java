package com.lam.auth.service;

import com.lam.auth.domain.User;
import com.lam.auth.domain.UserStatus;
import com.lam.auth.dto.LoginRequest;
import com.lam.auth.dto.RegisterRequest;
import com.lam.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final JwtService jwtService;
    private final RedisTemplate redisTemplate;

    public void register(RegisterRequest request) {

        if (userRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new RuntimeException("Phone already exists");
        }

        User user = new User();
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setStatus(UserStatus.PENDING.name());

        userRepository.save(user);

        String otp = otpService.generateAndSaveOtp(request.getPhone());
        System.out.println("OTP (demo): " + otp);
    }

    public void verifyOtp(String phone, String otp) {

        boolean valid = otpService.verifyOtp(phone, otp);
        if (!valid) throw new RuntimeException("Invalid OTP");

        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.ACTIVE.name());
        userRepository.save(user);
    }

    public String login(LoginRequest request) {

        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!UserStatus.ACTIVE.name().equals(user.getStatus())) {
            throw new RuntimeException("User not activated");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getPhone());

        // Save session to Redis with TTL 5 minutes
        redisTemplate.opsForValue().set(
                "SESSION:" + user.getPhone(),
                token,
                Duration.ofMinutes(5)
        );

        return token;
    }
}