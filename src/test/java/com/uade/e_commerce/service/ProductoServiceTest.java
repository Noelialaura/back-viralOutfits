package com.uade.e_commerce.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.uade.e_commerce.exception.BusinessRuleException;
import com.uade.e_commerce.exception.ResourceNotFoundException;
import com.uade.e_commerce.model.Categoria;
import com.uade.e_commerce.model.Producto;
import com.uade.e_commerce.repository.CarritoItemRepository;
import com.uade.e_commerce.repository.CategoriaRepository;
import com.uade.e_commerce.repository.PedidoItemRepository;
import com.uade.e_commerce.repository.ProductoRepository;

/**
 * Tests unitarios de ProductoService: los repositorios se reemplazan por mocks de Mockito,
 * asi que no hace falta base de datos y se prueba solo la logica del service.
 */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private PedidoItemRepository pedidoItemRepository;
    @Mock
    private CarritoItemRepository carritoItemRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    @DisplayName("Buscar un producto que no existe lanza ResourceNotFoundException")
    void getProductoInexistenteLanza404() {
        when(productoRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.getProducto(5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Producto no encontrado con id 5");
    }

    @Test
    @DisplayName("No se puede eliminar un producto que ya forma parte de pedidos")
    void eliminarProductoConPedidosLanzaBusinessRule() {
        Producto producto = producto(1L, "Remera", categoria(1L, "Remeras"));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(pedidoItemRepository.existsByVarianteProductoProductoId(1L)).thenReturn(true);

        assertThatThrownBy(() -> productoService.eliminarProducto(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("forma parte de pedidos");

        verify(productoRepository, never()).delete(any());
    }

    private static Categoria categoria(Long id, String nombre) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNombre(nombre);
        return categoria;
    }

    private static Producto producto(Long id, String nombre, Categoria categoria) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre(nombre);
        producto.setPrecio(10000.0);
        producto.setCategoria(categoria);
        return producto;
    }
}
