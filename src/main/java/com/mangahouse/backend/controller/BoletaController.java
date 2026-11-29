package com.mangahouse.backend.controller;

import com.mangahouse.backend.dto.BoletaRequest;
import com.mangahouse.backend.dto.BoletaResponse;
import com.mangahouse.backend.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Compras (boletas) y su detalle")
public class BoletaController {

    private final BoletaService service;

    public BoletaController(BoletaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas (ADMIN y VENDEDOR)")
    public List<BoletaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una boleta con su detalle (ADMIN y VENDEDOR)")
    public BoletaResponse obtener(@PathVariable("id") Long id) {
        return service.obtener(id);
    }

    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar las boletas de un usuario (ADMIN y VENDEDOR)")
    public List<BoletaResponse> listarPorUsuario(@PathVariable("usuarioId") Long usuarioId) {
        return service.listarPorUsuario(usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear una compra a nombre del usuario autenticado: valida y descuenta stock")
    public BoletaResponse crear(@Valid @RequestBody BoletaRequest request, Authentication authentication) {
        return service.crearPorEmail(authentication.getName(), request.items());
    }

    @PutMapping("/{id}/anular")
    @Operation(summary = "Anular una boleta y devolver el stock (ADMIN)")
    public BoletaResponse anular(@PathVariable("id") Long id) {
        return service.anular(id);
    }
}
