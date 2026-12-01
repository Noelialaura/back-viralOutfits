
package com.uade.e_commerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uade.e_commerce.model.Carrito;

@Repository
public interface CarritoRepository extends JpaRepository<Carrito, Long> {

    // Obtener todos los carritos
    default List<Carrito> getAll() {
        return findAll();
    }

    // Obtener un carrito por ID
    default Optional<Carrito> getByID(Long id) {
        return findById(id);
    }

    // Agregar o guardar un carrito
    default Carrito add(Carrito carrito) {
        return save(carrito);
    }

    // Eliminar un carrito
    default void delete(Long id) {
        deleteById(id);
    }

    // Buscar el carrito de un usuario
    Optional<Carrito> findByUsuarioId(Long usuarioId);
}
