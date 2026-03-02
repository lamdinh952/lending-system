package com.lam.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final StringRedisTemplate redisTemplate;
    private final SecureRandom secureRandom = new SecureRandom();

    private static final String PREFIX = "otp:register:";
    private static final Duration TTL = Duration.ofMinutes(2);

    public String generateAndSaveOtp(String phone) {
        String otp = String.format("%06d", secureRandom.nextInt(999999));

        redisTemplate.opsForValue()
                .set(PREFIX + phone, otp, TTL);

        return otp;
    }

    public boolean verifyOtp(String phone, String inputOtp) {
        String key = PREFIX + phone;
        String savedOtp = redisTemplate.opsForValue().get(key);

        if (savedOtp == null) return false;
        if (!savedOtp.equals(inputOtp)) return false;

        redisTemplate.delete(key);
        return true;
    }
}