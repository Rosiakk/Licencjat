package com.daniel.asystent_finansowy.service;

import com.daniel.asystent_finansowy.dto.LoginRequest;
import com.daniel.asystent_finansowy.dto.RegisterRequest;
import com.daniel.asystent_finansowy.entity.User;
import com.daniel.asystent_finansowy.exeption.UserConflictException;
import com.daniel.asystent_finansowy.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public void register(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.username())) {
            throw new UserConflictException("Username already exists");
        }
        if (userRepository.existsByEmail(registerRequest.email())) {
            throw new UserConflictException("Email already exists");
        }

        String hashedPassword = passwordEncoder.encode(registerRequest.password());
        User user = new User(registerRequest.username(), registerRequest.email(), hashedPassword);

        userRepository.save(user);
    }

    public String login(LoginRequest loginRequest) {
        Optional<User> userOptional = userRepository.findByUsername(loginRequest.username());

        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("Username or password is incorrect");
        }

        User user = userOptional.get();

        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new IllegalArgumentException("Username or password is incorrect");
        }

        return jwtService.generateToken(user.getUsername());
    }
}