package com.formulagrid.FormulaGrid.postgres.controller;

import com.formulagrid.FormulaGrid.postgres.dto.request.LoginRequest;
import com.formulagrid.FormulaGrid.postgres.dto.request.RegisterRequest;
import com.formulagrid.FormulaGrid.postgres.dto.response.AuthResponse;
import com.formulagrid.FormulaGrid.postgres.security.AuthenticatedUser;
import com.formulagrid.FormulaGrid.postgres.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    public record MeResponse(Long userId, String username){}

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request){
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request){
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(@AuthenticationPrincipal AuthenticatedUser user){
        return ResponseEntity.ok(new MeResponse(user.id(), user.username()));
    }
}
