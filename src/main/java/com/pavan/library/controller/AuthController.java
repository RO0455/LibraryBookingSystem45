package com.pavan.library.controller;

import com.pavan.library.config.JwtService;
import com.pavan.library.dto.AuthRequest;
import com.pavan.library.dto.AuthResponse;
import com.pavan.library.entity.Users;
import com.pavan.library.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /* =========================
       REGISTER (NORMAL USERS)
       ========================= */
    @PostMapping("/register")
    public String register(@RequestBody Users user) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("USER");
        }

        usersRepository.save(user);
        return "User registered successfully";
    }

    /* =========================
       LOGIN (HARDCODED ADMIN)
       ========================= */
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {

        Users user = usersRepository.findByEmail(request.getEmail());

        if (user == null ||
            !passwordEncoder.matches(request.getPassword(), user.getPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
        );

        return new AuthResponse(token);
    }
}