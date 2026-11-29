package com.mangahouse.backend.service;

import com.mangahouse.backend.dto.AuthResponse;
import com.mangahouse.backend.dto.LoginRequest;
import com.mangahouse.backend.dto.RegisterRequest;
import com.mangahouse.backend.dto.UsuarioRequest;
import com.mangahouse.backend.dto.UsuarioResponse;
import com.mangahouse.backend.model.Rol;
import com.mangahouse.backend.model.Usuario;
import com.mangahouse.backend.repository.UsuarioRepository;
import com.mangahouse.backend.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager,
                       UsuarioRepository usuarioRepository,
                       UsuarioService usuarioService,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        // Spring Security compara la contraseña con el hash BCrypt; si falla lanza BadCredentialsException
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        Usuario usuario = buscarPorEmail(email);
        return construirRespuesta(usuario);
    }

    /** El registro público SIEMPRE crea usuarios con rol CLIENTE (nadie puede auto-asignarse ADMIN). */
    public AuthResponse registrar(RegisterRequest request) {
        UsuarioResponse nuevo = usuarioService.crear(
                new UsuarioRequest(request.nombre(), request.email(), request.password(), Rol.CLIENTE));
        Usuario usuario = buscarPorEmail(nuevo.email());
        return construirRespuesta(usuario);
    }

    /** Renueva la sesión: recibe un refresh token válido y entrega un par de tokens nuevo. */
    public AuthResponse renovar(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.leer(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("Refresh token inválido o vencido");
        }
        if (!"refresh".equals(claims.get("tipo", String.class))) {
            throw new BadCredentialsException("El token recibido no es un refresh token");
        }
        Usuario usuario = usuarioRepository.findByEmail(claims.getSubject())
                .orElseThrow(() -> new BadCredentialsException("El usuario ya no existe"));
        return construirRespuesta(usuario);
    }

    public UsuarioResponse perfil(String email) {
        return aResponse(buscarPorEmail(email));
    }

    private Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        return new AuthResponse(
                jwtService.generarAccessToken(usuario),
                jwtService.generarRefreshToken(usuario),
                "Bearer",
                aResponse(usuario));
    }

    private UsuarioResponse aResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getFechaRegistro());
    }
}
