package com.mangahouse.backend.security;

import com.mangahouse.backend.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Genera y verifica los tokens JWT.
 * - Access token: dura poco (30 min) y es el que se envía en cada petición.
 * - Refresh token: dura más (7 días) y solo sirve para pedir un access token nuevo.
 * Ambos se firman con HMAC-SHA256 usando una clave secreta que NO está en el código.
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long accessMinutos;
    private final long refreshDias;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.access-expiration-minutes}") long accessMinutos,
                      @Value("${jwt.refresh-expiration-days}") long refreshDias) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutos = accessMinutos;
        this.refreshDias = refreshDias;
    }

    public String generarAccessToken(Usuario usuario) {
        return construir(usuario, "access", Duration.ofMinutes(accessMinutos));
    }

    public String generarRefreshToken(Usuario usuario) {
        return construir(usuario, "refresh", Duration.ofDays(refreshDias));
    }

    /**
     * Verifica la firma y la fecha de expiración y devuelve el contenido del token.
     * Si el token fue alterado o está vencido, lanza una JwtException.
     */
    public Claims leer(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private String construir(Usuario usuario, String tipo, Duration duracion) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(usuario.getEmail())
                .claim("rol", usuario.getRol().name())
                .claim("tipo", tipo)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(duracion)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }
}
