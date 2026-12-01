
package com.uade.e_commerce.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.uade.e_commerce.DTO.Carrito.CarritoItemRequestDTO;
import com.uade.e_commerce.DTO.Carrito.CarritoItemResponseDTO;
import com.uade.e_commerce.DTO.Carrito.CarritoItemUpdateDTO;
import com.uade.e_commerce.DTO.Carrito.CarritoResponseDTO;
import com.uade.e_commerce.exception.BusinessRuleException;
import com.uade.e_commerce.exception.ResourceNotFoundException;
import com.uade.e_commerce.model.Carrito;
import com.uade.e_commerce.model.CarritoItem;
import com.uade.e_commerce.model.Usuario;
import com.uade.e_commerce.model.VarianteProducto;
import com.uade.e_commerce.repository.CarritoRepository;
import com.uade.e_commerce.repository.UsuarioRepository;
import com.uade.e_commerce.repository.VarianteProductoRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final UsuarioRepository usuarioRepository;
    private final VarianteProductoRepository varianteProductoRepository;

    public CarritoService(CarritoRepository carritoRepository,
                          UsuarioRepository usuarioRepository,
                          VarianteProductoRepository varianteProductoRepository) {
        this.carritoRepository = carritoRepository;
        this.usuarioRepository = usuarioRepository;
        this.varianteProductoRepository = varianteProductoRepository;
    }

    // ==========================
    // CRUD GENERAL DE CARRITO
    // ==========================

    // Obtener todos los carritos
    public List<CarritoResponseDTO> getAll() {
        return carritoRepository.getAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    // Obtener carrito por ID
    public CarritoResponseDTO getByID(Long id) {
        Carrito carrito = carritoRepository.getByID(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Carrito no encontrado con id " + id));

        return toResponseDTO(carrito);
    }

    // Agregar un carrito
    public CarritoResponseDTO add(Carrito carrito) {

        if (carrito.getUsuario() == null ||
                carrito.getUsuario().getId() == null) {
            throw new BusinessRuleException(
                    "El carrito debe tener un usuario");
        }

        Usuario usuario = usuarioRepository.findById(
                carrito.getUsuario().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado"));

        if (carritoRepository.findByUsuarioId(usuario.getId()).isPresent()) {
            throw new BusinessRuleException(
                    "El usuario ya tiene un carrito");
        }

        carrito.setUsuario(usuario);
        carrito.setFechaCreacion(LocalDateTime.now());

        if (carrito.getCarritoItems() == null) {
            carrito.setCarritoItems(new ArrayList<>());
        }

        return toResponseDTO(carritoRepository.add(carrito));
    }

    // Eliminar carrito por ID
    public void delete(Long id) {
        carritoRepository.getByID(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Carrito no encontrado con id " + id));

        carritoRepository.delete(id);
    }

    // ==========================
    // OPERACIONES DEL USUARIO
    // ==========================

    public CarritoResponseDTO obtenerCarritoPorUsuario(Long usuarioId) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        return toResponseDTO(carrito);
    }

    public CarritoResponseDTO agregarItem(Long usuarioId, CarritoItemRequestDTO dto) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);

        VarianteProducto variante = varianteProductoRepository.findById(dto.getVarianteProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Variante no encontrada con id " + dto.getVarianteProductoId()));

        if (carrito.getCarritoItems() == null) {
            carrito.setCarritoItems(new ArrayList<>());
        }

        Optional<CarritoItem> itemExistente = carrito.getCarritoItems().stream()
                .filter(item -> item.getVarianteProducto().getId().equals(variante.getId()))
                .findFirst();

        int cantidadFinal = dto.getCantidad();

        if (itemExistente.isPresent()) {
            cantidadFinal += itemExistente.get().getCantidad();
        }

        if (cantidadFinal > variante.getStock()) {
            throw new BusinessRuleException("Stock insuficiente para el producto seleccionado. Stock disponible: " + variante.getStock());
        }

        if (itemExistente.isPresent()) {
            itemExistente.get().setCantidad(cantidadFinal);
        } else {
            CarritoItem nuevoItem = new CarritoItem();
            nuevoItem.setCarrito(carrito);
            nuevoItem.setVarianteProducto(variante);
            nuevoItem.setCantidad(dto.getCantidad());
            carrito.getCarritoItems().add(nuevoItem);
        }

        return toResponseDTO(carritoRepository.save(carrito));
    }

    public CarritoResponseDTO actualizarCantidadItem(Long usuarioId, Long itemId, CarritoItemUpdateDTO dto) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);

        CarritoItem item = carrito.getCarritoItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("El item con id " + itemId + " no se encuentra en el carrito"));

        VarianteProducto variante = item.getVarianteProducto();

        if (dto.getCantidad() > variante.getStock()) {
            throw new BusinessRuleException("Stock insuficiente para el producto seleccionado. Stock disponible: " + variante.getStock());
        }

        item.setCantidad(dto.getCantidad());

        return toResponseDTO(carritoRepository.save(carrito));
    }

    public CarritoResponseDTO eliminarItem(Long usuarioId, Long itemId) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);

        boolean eliminado = carrito.getCarritoItems().removeIf(item -> item.getId().equals(itemId));

        if (!eliminado) {
            throw new ResourceNotFoundException("El item con id " + itemId + " no se encuentra en el carrito");
        }

        return toResponseDTO(carritoRepository.save(carrito));
    }

    public CarritoResponseDTO vaciarCarrito(Long usuarioId) {
        Carrito carrito = obtenerOCrearCarrito(usuarioId);
        carrito.getCarritoItems().clear();

        return toResponseDTO(carritoRepository.save(carrito));
    }

    public Carrito obtenerOCrearCarrito(Long usuarioId) {
        return carritoRepository.findByUsuarioId(usuarioId).orElseGet(() -> {
            Usuario usuario = usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + usuarioId));

            Carrito nuevoCarrito = new Carrito();
            nuevoCarrito.setUsuario(usuario);
            nuevoCarrito.setFechaCreacion(LocalDateTime.now());
            nuevoCarrito.setCarritoItems(new ArrayList<>());

            return carritoRepository.save(nuevoCarrito);
        });
    }

    // ==========================
    // CONVERSIÓN A DTO
    // ==========================

    private CarritoResponseDTO toResponseDTO(Carrito carrito) {
        List<CarritoItemResponseDTO> itemsDTO = carrito.getCarritoItems().stream().map(item -> {
            VarianteProducto v = item.getVarianteProducto();
            double precio = v.getProducto().getPrecio();
            double subtotal = precio * item.getCantidad();

            return new CarritoItemResponseDTO(
                    item.getId(),
                    v.getId(),
                    v.getProducto().getNombre(),
                    v.getTalle(),
                    v.getColor(),
                    precio,
                    item.getCantidad(),
                    subtotal
            );
        }).toList();

        double total = itemsDTO.stream()
                .mapToDouble(CarritoItemResponseDTO::getSubtotal)
                .sum();

        return new CarritoResponseDTO(
                carrito.getId(),
                carrito.getUsuario().getId(),
                carrito.getFechaCreacion(),
                itemsDTO,
                total
        );
    }
}
