package com.lpt.service;

import com.lpt.model.*;
import com.lpt.repository.AuthUserRepository;
import com.lpt.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthUserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(AuthUserRepository repo,
                       PasswordEncoder encoder,
                       JwtUtil jwtUtil) {
        this.repo    = repo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(AuthRequest req) {
        if (repo.existsByEmail(req.getEmail()))
            throw new RuntimeException("Email already registered");
        AuthUser u = new AuthUser();
        u.setEmail(req.getEmail());
        u.setName(req.getName());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setRole(req.getRole() != null ? req.getRole() : "STUDENT");
        AuthUser saved = repo.save(u);
        String token = jwtUtil.generateToken(
            saved.getEmail(), saved.getRole(), saved.getId());
        return new AuthResponse(token, saved.getName(),
            saved.getEmail(), saved.getRole(), saved.getId());
    }

    public AuthResponse login(AuthRequest req) {
        AuthUser u = repo.findByEmail(req.getEmail())
            .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        if (!encoder.matches(req.getPassword(), u.getPassword()))
            throw new RuntimeException("Invalid email or password");
        String token = jwtUtil.generateToken(
            u.getEmail(), u.getRole(), u.getId());
        return new AuthResponse(token, u.getName(),
            u.getEmail(), u.getRole(), u.getId());
    }
}