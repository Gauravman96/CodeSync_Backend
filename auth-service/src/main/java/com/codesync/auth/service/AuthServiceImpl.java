package com.codesync.auth.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.codesync.auth.dto.*;
import com.codesync.auth.entity.User;
import com.codesync.auth.repository.UserRepository;
import com.codesync.auth.security.JwtUtil;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository repo;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public AuthResponse register(RegisterRequest req) {

        if (repo.existsByEmail(req.getEmail())) {
            return new AuthResponse("Email exists", null);
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRole("USER");

        repo.save(user);

        return new AuthResponse("Registered", null);
    }

    @Override
    public AuthResponse login(LoginRequest req) {

        User user = repo.findByEmail(req.getEmail()).orElse(null);

        if (user == null || !encoder.matches(req.getPassword(), user.getPassword())) {
            return new AuthResponse("Invalid", null);
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse("Success", token);
    }
}