package com.uade.e_commerce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.uade.e_commerce.DTO.Pedido.PedidoRequestDTO;
import com.uade.e_commerce.DTO.Pedido.PedidoResponseDTO;
import com.uade.e_commerce.exception.BusinessRuleException;
import com.uade.e_commerce.model.Carrito;
import com.uade.e_commerce.model.CarritoItem;
import com.uade.e_commerce.model.EstadoPedido;
import com.uade.e_commerce.model.Pedido;
import com.uade.e_commerce.model.PedidoItem;
import com.uade.e_commerce.model.Producto;
import com.uade.e_commerce.model.Usuario;
import com.uade.e_commerce.model.VarianteProducto;
import com.uade.e_commerce.repository.PedidoRepository;
import com.uade.e_commerce.repository.UsuarioRepository;
import com.uade.e_commerce.repository.VarianteProductoRepository;

/**
 * Tests unitarios del checkout y la consulta de pedidos. Es la logica mas critica del
 * negocio: calcula el total, descuenta stock y vacia el carrito.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final Long CLIENTE_ID = 1L;
    private static final PedidoRequestDTO CHECKOUT = new PedidoRequestDTO("Tarjeta", "Lima 775, CABA");

    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private CarritoService carritoService;
    @Mock
    private VarianteProductoRepository varianteProductoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    @DisplayName("Checkout con mas unidades que el stock lanza BusinessRuleException y no guarda nada")
    void crearPedidoSinStockFalla() {
        Carrito carrito = carrito(usuario(CLIENTE_ID));
        VarianteProducto variante = variante(10L, "Remera", 5000.0, 2);
        carrito.getCarritoItems().add(item(carrito, variante, 3));
        when(carritoService.obtenerOCrearCarrito(CLIENTE_ID)).thenReturn(carrito);

        assertThatThrownBy(() -> pedidoService.crearPedido(CLIENTE_ID, CHECKOUT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Stock insuficiente para Remera");

        verify(pedidoRepository, never()).save(any());
        verify(carritoService, never()).vaciarCarrito(any());
        assertThat(variante.getStock()).isEqualTo(2);
    }

    @Test
    @DisplayName("Checkout correcto calcula el total, descuenta stock y vacia el carrito")
    void crearPedidoCorrecto() {
        Carrito carrito = carrito(usuario(CLIENTE_ID));
        VarianteProducto remera = variante(10L, "Remera", 5000.0, 10);
        VarianteProducto jean = variante(20L, "Jean", 20000.0, 4);
        carrito.getCarritoItems().add(item(carrito, remera, 2));
        carrito.getCarritoItems().add(item(carrito, jean, 1));
        when(carritoService.obtenerOCrearCarrito(CLIENTE_ID)).thenReturn(carrito);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponseDTO pedido = pedidoService.crearPedido(CLIENTE_ID, CHECKOUT);

        assertThat(pedido.getTotal()).isEqualTo(30000.0);
        assertThat(pedido.getEstadoPedido()).isEqualTo(EstadoPedido.PENDIENTE);
        assertThat(pedido.getItems()).hasSize(2);
        assertThat(remera.getStock()).isEqualTo(8);
        assertThat(jean.getStock()).isEqualTo(3);
        verify(carritoService).vaciarCarrito(CLIENTE_ID);
    }

    @Test
    @DisplayName("Un CLIENTE no puede consultar el pedido de otro usuario")
    void clienteNoPuedeVerPedidoAjeno() {
        Pedido pedidoAjeno = pedido(50L, usuario(2L));
        when(pedidoRepository.findById(50L)).thenReturn(Optional.of(pedidoAjeno));

        assertThatThrownBy(() -> pedidoService.getPedido(50L, CLIENTE_ID, false))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Eliminar un pedido devuelve el stock a cada variante")
    void eliminarPedidoRestituyeStock() {
        Pedido pedido = pedido(50L, usuario(CLIENTE_ID));
        VarianteProducto remera = variante(10L, "Remera", 5000.0, 8);
        PedidoItem item = new PedidoItem();
        item.setVarianteProducto(remera);
        item.setCantidad(2);
        pedido.getPedidoItems().add(item);
        when(pedidoRepository.findById(50L)).thenReturn(Optional.of(pedido));

        pedidoService.eliminarPedido(50L);

        assertThat(remera.getStock()).isEqualTo(10);
        verify(varianteProductoRepository).save(remera);
        verify(pedidoRepository).delete(pedido);
    }

    @Test
    @DisplayName("Checkout con el carrito vacio lanza BusinessRuleException")
    void crearPedidoConCarritoVacioFalla() {
        when(carritoService.obtenerOCrearCarrito(CLIENTE_ID)).thenReturn(carrito(usuario(CLIENTE_ID)));

        assertThatThrownBy(() -> pedidoService.crearPedido(CLIENTE_ID, CHECKOUT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("carrito esta vacio");

        verify(pedidoRepository, never()).save(any());
    }

    private static Usuario usuario(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        return usuario;
    }

    private static Carrito carrito(Usuario usuario) {
        Carrito carrito = new Carrito();
        carrito.setUsuario(usuario);
        carrito.setCarritoItems(new ArrayList<>());
        return carrito;
    }

    private static VarianteProducto variante(Long id, String nombreProducto, double precio, int stock) {
        Producto producto = new Producto();
        producto.setNombre(nombreProducto);
        producto.setPrecio(precio);

        VarianteProducto variante = new VarianteProducto();
        variante.setId(id);
        variante.setTalle("M");
        variante.setColor("Negro");
        variante.setStock(stock);
        variante.setProducto(producto);
        return variante;
    }

    private static CarritoItem item(Carrito carrito, VarianteProducto variante, int cantidad) {
        CarritoItem item = new CarritoItem();
        item.setCarrito(carrito);
        item.setVarianteProducto(variante);
        item.setCantidad(cantidad);
        return item;
    }

    private static Pedido pedido(Long id, Usuario usuario) {
        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setUsuario(usuario);
        pedido.setEstadoPedido(EstadoPedido.PENDIENTE);
        pedido.setPedidoItems(new ArrayList<>(List.of()));
        return pedido;
    }
}
