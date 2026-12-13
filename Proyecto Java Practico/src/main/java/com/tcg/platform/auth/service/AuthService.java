package com.tcg.platform.auth.service;

import com.tcg.platform.auth.dto.AuthResponse;
import com.tcg.platform.auth.dto.LoginRequest;
import com.tcg.platform.auth.dto.RegisterRequest;
import com.tcg.platform.auth.entity.Role;
import com.tcg.platform.auth.entity.User;
import com.tcg.platform.auth.repository.UserRepository;
import com.tcg.platform.auth.security.JwtUtil;
import com.tcg.platform.auth.security.UserDetailsImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("El correo electrónico ya está en uso");
        }

        User user = new User(
            request.username(),
            request.email(),
            passwordEncoder.encode(request.password()),
            request.role() != null ? request.role() : Role.MEMBER
        );
        userRepository.save(user);

        UserDetails userDetails = UserDetailsImpl.build(user);
        String token = jwtUtil.generateToken(userDetails);
        return new AuthResponse(token, "Bearer", user.getUsername(), user.getRole());
    }

    public AuthResponse authenticate(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));

        UserDetails userDetails = UserDetailsImpl.build(user);
        String token = jwtUtil.generateToken(userDetails);
        return new AuthResponse(token, "Bearer", user.getUsername(), user.getRole());
    }
}
