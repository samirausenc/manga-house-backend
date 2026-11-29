package com.mangahouse.backend.dto;

public record DetalleBoletaResponse(
        Long productoId,
        String productoNombre,
        Integer cantidad,
        Integer precioUnitario,
        Integer subtotal) {
}
