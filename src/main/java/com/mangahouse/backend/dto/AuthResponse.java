package com.mangahouse.backend.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tipo,
        UsuarioResponse usuario) {
}
