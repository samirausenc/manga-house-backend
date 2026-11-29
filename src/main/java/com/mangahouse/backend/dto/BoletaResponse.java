package com.mangahouse.backend.dto;

import com.mangahouse.backend.model.EstadoBoleta;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaResponse(
        Long id,
        LocalDateTime fecha,
        Integer total,
        EstadoBoleta estado,
        Long usuarioId,
        String usuarioNombre,
        List<DetalleBoletaResponse> detalles) {
}
