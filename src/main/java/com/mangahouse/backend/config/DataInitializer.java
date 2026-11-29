package com.mangahouse.backend.config;

import com.mangahouse.backend.model.Categoria;
import com.mangahouse.backend.model.Producto;
import com.mangahouse.backend.model.Rol;
import com.mangahouse.backend.model.Usuario;
import com.mangahouse.backend.repository.CategoriaRepository;
import com.mangahouse.backend.repository.ProductoRepository;
import com.mangahouse.backend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Carga datos de ejemplo la primera vez que corre la app (solo si las tablas están vacías).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository,
                           UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            Categoria manga = crearCategoria("Manga", "Tomos de manga");
            Categoria figuras = crearCategoria("Figuras", "Figuras de colección");
            Categoria accesorios = crearCategoria("Accesorios", "Pósters y accesorios");

            crearProducto("One Piece Vol. 1", 9990, 25, "/img/onepiece.webp", manga);
            crearProducto("Naruto Vol. 1", 8990, 18, "/img/naruto.jpg", manga);
            crearProducto("Berserk Deluxe Vol. 1", 24990, 7, "/img/berserk.webp", manga);
            crearProducto("Figura Goku Ultra Instinto", 39990, 5, "/img/goku-ui.jpg", figuras);
            crearProducto("Figura Luffy Gear 5", 44990, 3, "/img/luffy-gear5.webp", figuras);
            crearProducto("Póster Attack on Titan", 5990, 40, "/img/aot-poster.webp", accesorios);
        }

        if (usuarioRepository.count() == 0) {
            crearUsuario("Administrador", "admin@mangahouse.cl", "Admin123", Rol.ADMIN);
            crearUsuario("Vendedor", "vendedor@mangahouse.cl", "Vendedor123", Rol.VENDEDOR);
            crearUsuario("Cliente", "cliente@mangahouse.cl", "Cliente123", Rol.CLIENTE);
        }
    }

    private Categoria crearCategoria(String nombre, String descripcion) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        return categoriaRepository.save(c);
    }

    private void crearProducto(String nombre, int precio, int stock, String imagen, Categoria categoria) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setStock(stock);
        p.setImagen(imagen);
        p.setCategoria(categoria);
        productoRepository.save(p);
    }

    private void crearUsuario(String nombre, String email, String password, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setRol(rol);
        usuarioRepository.save(u);
    }
}
