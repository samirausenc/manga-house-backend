package com.mangahouse.backend.controller;

import com.mangahouse.backend.dto.AuthResponse;
import com.mangahouse.backend.dto.LoginRequest;
import com.mangahouse.backend.dto.RefreshRequest;
import com.mangahouse.backend.dto.RegisterRequest;
import com.mangahouse.backend.dto.UsuarioResponse;
import com.mangahouse.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Login, registro, renovación de token y perfil")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión: entrega access token y refresh token")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente nuevo y dejarlo con sesión iniciada")
    public AuthResponse registrar(@Valid @RequestBody RegisterRequest request) {
        return service.registrar(request);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar tokens usando un refresh token válido")
    public AuthResponse renovar(@Valid @RequestBody RefreshRequest request) {
        return service.renovar(request.refreshToken());
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario autenticado (sirve para restaurar la sesión al recargar)")
    public UsuarioResponse perfil(Authentication authentication) {
        return service.perfil(authentication.getName());
    }
}
