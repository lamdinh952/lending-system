package com.lam.auth.aop;

import com.lam.auth.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
@Order(-1)
public class TokenAspect {

    private final JwtService jwtService;
    private final HttpServletRequest request;

    @Before("@annotation(com.lam.auth.aop.RequireToken)")
    public void checkToken() {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing token");
        }

        String token = authHeader.substring(7);

        try {
            jwtService.extractPhone(token);
        } catch (Exception e) {
            throw new RuntimeException("Invalid token");
        }
    }
}