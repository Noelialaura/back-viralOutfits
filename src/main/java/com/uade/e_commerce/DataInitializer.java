
package com.uade.e_commerce;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.uade.e_commerce.model.Categoria;
import com.uade.e_commerce.model.Producto;
import com.uade.e_commerce.model.VarianteProducto;
import com.uade.e_commerce.repository.CategoriaRepository;
import com.uade.e_commerce.repository.ProductoRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarProductos(
            CategoriaRepository categoriaRepository,
            ProductoRepository productoRepository) {

        return args -> {

            // Evita duplicar los productos cada vez que inicia el backend.
            if (productoRepository.count() > 0) {
                System.out.println("Ya existen productos. No se cargan datos de prueba.");
                return;
            }

            Categoria buzos = obtenerCategoria(
                    categoriaRepository, "Buzos", "Buzos y hoodies");

            Categoria remeras = obtenerCategoria(
                    categoriaRepository, "Remeras", "Remeras urbanas");

            // BUZO 1
            Producto buzo1 = crearProducto(
                    "Buzo Oversize Basic",
                    "Buzo oversize de algodón, cómodo para uso diario.",
                    35000.0, "ViralOutfits", buzos);

            agregarVariante(buzo1, "S", "Negro", 10);
            agregarVariante(buzo1, "M", "Negro", 10);
            agregarVariante(buzo1, "L", "Negro", 10);
            agregarVariante(buzo1, "M", "Gris", 8);

            // BUZO 2
            Producto buzo2 = crearProducto(
                    "Buzo Hoodie Urban",
                    "Hoodie urbano con capucha y bolsillo frontal.",
                    42000.0, "ViralOutfits", buzos);

            agregarVariante(buzo2, "M", "Beige", 8);
            agregarVariante(buzo2, "L", "Beige", 8);
            agregarVariante(buzo2, "M", "Negro", 10);
            agregarVariante(buzo2, "L", "Negro", 10);

            // REMERA 1
            Producto remera1 = crearProducto(
                    "Remera Classic",
                    "Remera clásica de algodón.",
                    18000.0, "ViralOutfits", remeras);

            agregarVariante(remera1, "S", "Blanco", 15);
            agregarVariante(remera1, "M", "Blanco", 15);
            agregarVariante(remera1, "L", "Blanco", 15);
            agregarVariante(remera1, "M", "Negro", 12);

            // REMERA 2
            Producto remera2 = crearProducto(
                    "Remera Oversize Street",
                    "Remera oversize de estilo urbano.",
                    22000.0, "ViralOutfits", remeras);

            agregarVariante(remera2, "M", "Blanco", 10);
            agregarVariante(remera2, "L", "Blanco", 10);
            agregarVariante(remera2, "XL", "Blanco", 8);
            agregarVariante(remera2, "M", "Negro", 10);
            agregarVariante(remera2, "L", "Negro", 10);

            productoRepository.saveAll(
                    List.of(buzo1, buzo2, remera1, remera2));

            System.out.println("Se cargaron 4 productos de prueba correctamente.");
        };
    }

    private Categoria obtenerCategoria(
            CategoriaRepository repository,
            String nombre,
            String descripcion) {

        return repository.findAll().stream()
                .filter(c -> c.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElseGet(() -> {
                    Categoria categoria = new Categoria();
                    categoria.setNombre(nombre);
                    categoria.setDescripcion(descripcion);
                    return repository.save(categoria);
                });
    }

    private Producto crearProducto(
            String nombre,
            String descripcion,
            Double precio,
            String marca,
            Categoria categoria) {

        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setMarca(marca);
        producto.setCategoria(categoria);

        return producto;
    }

    private void agregarVariante(
            Producto producto,
            String talle,
            String color,
            int stock) {

        VarianteProducto variante = new VarianteProducto();
        variante.setTalle(talle);
        variante.setColor(color);
        variante.setStock(stock);
        variante.setProducto(producto);

        producto.getVariantes().add(variante);
    }
}
