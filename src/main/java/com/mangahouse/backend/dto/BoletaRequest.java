package com.mangahouse.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BoletaRequest(
        @NotEmpty(message = "La boleta debe tener al menos un producto") @Valid List<ItemBoletaRequest> items) {
}
