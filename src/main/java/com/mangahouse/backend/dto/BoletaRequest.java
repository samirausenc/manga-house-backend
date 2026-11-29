package com.mangahouse.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BoletaRequest(
        @NotNull(message = "El usuario es obligatorio") Long usuarioId,
        @NotEmpty(message = "La boleta debe tener al menos un producto") @Valid List<ItemBoletaRequest> items) {
}
