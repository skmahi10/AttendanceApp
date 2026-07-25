package com.college.attendance.service;

import com.college.attendance.dto.request.LoginRequest;
import com.college.attendance.dto.request.RefreshRequest;
import com.college.attendance.dto.response.AuthResponse;
import com.college.attendance.entity.User;
import com.college.attendance.exception.BadCredentialsAppException;
import com.college.attendance.repository.UserRepository;
import com.college.attendance.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                        JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(BadCredentialsAppException::new);

        System.out.println("Username: " + request.username());
        System.out.println("Password match: " +
                passwordEncoder.matches(request.password(), user.getPasswordHash()));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsAppException();
        }

        String access = tokenProvider.generateAccessToken(user.getId(), user.getUsername(), user.getRole().name());
        String refresh = tokenProvider.generateRefreshToken(user.getId(), user.getUsername(), user.getRole().name());

        return new AuthResponse(access, refresh, user.getId(), user.getUsername(), user.getFullName(), user.getRole().name());
    }

    public AuthResponse refresh(RefreshRequest request) {
        if (!tokenProvider.isValid(request.refreshToken())) {
            throw new BadCredentialsAppException();
        }
        Claims claims = tokenProvider.parseClaims(request.refreshToken());
        if (!"refresh".equals(claims.get("type"))) {
            throw new BadCredentialsAppException();
        }
        Long userId = claims.get("uid", Long.class);
        User user = userRepository.findById(userId).orElseThrow(BadCredentialsAppException::new);
        if (!user.isActive()) {
            throw new BadCredentialsAppException();
        }

        String access = tokenProvider.generateAccessToken(user.getId(), user.getUsername(), user.getRole().name());
        String newRefresh = tokenProvider.generateRefreshToken(user.getId(), user.getUsername(), user.getRole().name());

        return new AuthResponse(access, newRefresh, user.getId(), user.getUsername(), user.getFullName(), user.getRole().name());
    }
}
