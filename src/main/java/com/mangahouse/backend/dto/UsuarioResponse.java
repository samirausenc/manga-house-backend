package com.mangahouse.backend.dto;

import com.mangahouse.backend.model.Rol;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombre,
        String email,
        Rol rol,
        LocalDateTime fechaRegistro) {
}
