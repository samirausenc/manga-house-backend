package com.mangahouse.backend.service;

import com.mangahouse.backend.dto.UsuarioRequest;
import com.mangahouse.backend.dto.UsuarioResponse;
import com.mangahouse.backend.exception.NegocioException;
import com.mangahouse.backend.exception.RecursoNoEncontradoException;
import com.mangahouse.backend.model.Usuario;
import com.mangahouse.backend.repository.BoletaRepository;
import com.mangahouse.backend.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          BoletaRepository boletaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll(Sort.by("id")).stream().map(this::aResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return aResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String email = request.email().trim().toLowerCase();
        validarPassword(request.password(), true);
        if (usuarioRepository.existsByEmail(email)) {
            throw new NegocioException("Ya existe un usuario con ese email");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(request.rol());
        return aResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscar(id);
        String email = request.email().trim().toLowerCase();
        usuarioRepository.findByEmail(email).ifPresent(otro -> {
            if (!otro.getId().equals(id)) {
                throw new NegocioException("Ya existe un usuario con ese email");
            }
        });
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(email);
        usuario.setRol(request.rol());
        // La contraseña es opcional al actualizar: solo se cambia si viene una nueva
        if (request.password() != null && !request.password().isBlank()) {
            validarPassword(request.password(), false);
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        return aResponse(usuarioRepository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        if (boletaRepository.existsByUsuarioId(id)) {
            throw new NegocioException("No se puede eliminar un usuario que tiene boletas asociadas");
        }
        usuarioRepository.delete(usuario);
    }

    private void validarPassword(String password, boolean obligatoria) {
        if (password == null || password.isBlank()) {
            if (obligatoria) {
                throw new NegocioException("La contraseña es obligatoria");
            }
            return;
        }
        if (password.length() < 6) {
            throw new NegocioException("La contraseña debe tener al menos 6 caracteres");
        }
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + id));
    }

    private UsuarioResponse aResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol(), u.getFechaRegistro());
    }
}
