package com.formulagrid.FormulaGrid.postgres.service;

import com.formulagrid.FormulaGrid.exception.DuplicateResourceException;
import com.formulagrid.FormulaGrid.postgres.dto.request.LoginRequest;
import com.formulagrid.FormulaGrid.postgres.dto.request.RegisterRequest;
import com.formulagrid.FormulaGrid.postgres.dto.response.AuthResponse;
import com.formulagrid.FormulaGrid.postgres.entity.User;
import com.formulagrid.FormulaGrid.postgres.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request){
        if(userRepository.existsByUsername(request.getUsername())){
            throw new DuplicateResourceException("Username already taken: " + request.getUsername());
        }
        if(userRepository.existsByEmail(request.getEmail())){
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User saved = userRepository.save(user);
        log.info("Registered new user: {}", saved.getUsername());

        String token = jwtService.generateToken(saved.getUsername(), saved.getId());
        return new AuthResponse(saved.getId(), saved.getUsername(), saved.getEmail(), token);
    }

    public AuthResponse login(LoginRequest request){
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid Username or Password"));

        if(!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())){
            throw new BadCredentialsException("Invalid Username or Password");
        }

        log.info("User logged in: {}", user.getUsername());
        String token = jwtService.generateToken(user.getUsername(), user.getId());
        return new AuthResponse(user.getId(), user.getUsername(), user.getEmail(), token);
    }
}
