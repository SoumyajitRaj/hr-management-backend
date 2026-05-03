package com.hr.hrsystem.controller;

import com.hr.hrsystem.config.JwtUtil;
import com.hr.hrsystem.dto.LoginRequestDTO;
import com.hr.hrsystem.dto.LoginResponseDTO;
import com.hr.hrsystem.entity.User;
import com.hr.hrsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    // LOGIN API
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO request) {

        // Username + password verify karega
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(),
                request.getPassword()
            )
        );

        // User DB se nikalo
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow();

        // Token generate karo
        String token = jwtUtil.generateToken(
            user.getUsername(),
            user.getRole()
        );

        return ResponseEntity.ok(
            new LoginResponseDTO(token, user.getUsername(), user.getRole())
        );
    }

    // REGISTER API (optional — admin use karega)
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody LoginRequestDTO request) {

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_USER");

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }
}