package com.pulse.wag.controllers;

import com.pulse.wag.auth.JwtUtil;
import com.pulse.wag.dtos.LoginRequest;
import com.pulse.wag.dtos.LoginResponse;
import com.pulse.wag.dtos.RegisterRequest;
import com.pulse.wag.dtos.RegisterResponse;
import com.pulse.wag.model.User;
import com.pulse.wag.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;

    public AuthController(
            UserRepository userRepository,
            JwtUtil jwtUtil,
            PasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        var user = userRepository.findByUsername(request.username())
                .orElseThrow();

        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        return new LoginResponse(jwtUtil.generateToken(user.getUsername()));
    }

    @PostMapping("/register")
    public RegisterResponse register(@RequestBody RegisterRequest request) {

        // Check if username already exists
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        // Encode password
        String encodedPassword = encoder.encode(request.password());

        // Save user
        User newUser = new User();
        newUser.setUsername(request.username());
        newUser.setPassword(encodedPassword);
        userRepository.save(newUser);

        return new RegisterResponse(
                newUser.getId(),
                newUser.getUsername(),
                "User registered successfully"
        );
    }
}
