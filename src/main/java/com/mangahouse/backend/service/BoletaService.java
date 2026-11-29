package com.mangahouse.backend.service;

import com.mangahouse.backend.dto.BoletaResponse;
import com.mangahouse.backend.dto.DetalleBoletaResponse;
import com.mangahouse.backend.dto.ItemBoletaRequest;
import com.mangahouse.backend.exception.NegocioException;
import com.mangahouse.backend.exception.RecursoNoEncontradoException;
import com.mangahouse.backend.model.Boleta;
import com.mangahouse.backend.model.DetalleBoleta;
import com.mangahouse.backend.model.EstadoBoleta;
import com.mangahouse.backend.model.Producto;
import com.mangahouse.backend.model.Usuario;
import com.mangahouse.backend.repository.BoletaRepository;
import com.mangahouse.backend.repository.ProductoRepository;
import com.mangahouse.backend.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public BoletaService(BoletaRepository boletaRepository,
                         UsuarioRepository usuarioRepository,
                         ProductoRepository productoRepository) {
        this.boletaRepository = boletaRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listar() {
        return boletaRepository.findAll(Sort.by("id")).stream().map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarPorUsuario(Long usuarioId) {
        return boletaRepository.findByUsuarioId(usuarioId).stream().map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    /** Crea la compra a nombre del usuario que inició sesión (se identifica por el email del token). */
    @Transactional
    public BoletaResponse crearPorEmail(String email, List<ItemBoletaRequest> items) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + email));
        return crear(usuario.getId(), items);
    }

    /**
     * Regla de negocio principal: crear una compra.
     * - Verifica que cada producto exista y que haya stock suficiente.
     * - Descuenta el stock y guarda el precio del momento.
     * - Calcula el total.
     * Todo ocurre en una sola transacción: si algo falla, no se guarda nada.
     */
    @Transactional
    public BoletaResponse crear(Long usuarioId, List<ItemBoletaRequest> items) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + usuarioId));
        if (items == null || items.isEmpty()) {
            throw new NegocioException("La boleta debe tener al menos un producto");
        }

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);

        int total = 0;
        for (ItemBoletaRequest item : items) {
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new NegocioException("La cantidad debe ser mayor a 0");
            }
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + item.productoId()));

            if (producto.getStock() < item.cantidad()) {
                throw new NegocioException("Stock insuficiente para '" + producto.getNombre()
                        + "'. Disponible: " + producto.getStock());
            }
            producto.setStock(producto.getStock() - item.cantidad());

            int subtotal = producto.getPrecio() * item.cantidad();
            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);
            boleta.agregarDetalle(detalle);

            total += subtotal;
        }

        boleta.setTotal(total);
        boleta.setEstado(EstadoBoleta.COMPLETADA);
        return aResponse(boletaRepository.save(boleta));
    }

    /** Anula una boleta y devuelve el stock a los productos. */
    @Transactional
    public BoletaResponse anular(Long id) {
        Boleta boleta = buscar(id);
        if (boleta.getEstado() == EstadoBoleta.ANULADA) {
            throw new NegocioException("La boleta ya está anulada");
        }
        for (DetalleBoleta detalle : boleta.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
        }
        boleta.setEstado(EstadoBoleta.ANULADA);
        return aResponse(boletaRepository.save(boleta));
    }

    private Boleta buscar(Long id) {
        return boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada: " + id));
    }

    private BoletaResponse aResponse(Boleta b) {
        List<DetalleBoletaResponse> detalles = b.getDetalles().stream()
                .map(d -> new DetalleBoletaResponse(
                        d.getProducto().getId(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getSubtotal()))
                .toList();
        return new BoletaResponse(
                b.getId(),
                b.getFecha(),
                b.getTotal(),
                b.getEstado(),
                b.getUsuario().getId(),
                b.getUsuario().getNombre(),
                detalles);
    }
}
