package com.uade.e_commerce.service;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.uade.e_commerce.DTO.Categoria.CategoriaResponseDTO;
import com.uade.e_commerce.DTO.Producto.ProductoRequestDTO;
import com.uade.e_commerce.DTO.Producto.ProductoResponseDTO;
import com.uade.e_commerce.DTO.VarianteProducto.VarianteProductoResponseDTO;
import com.uade.e_commerce.exception.BusinessRuleException;
import com.uade.e_commerce.exception.ResourceNotFoundException;
import com.uade.e_commerce.model.Categoria;
import com.uade.e_commerce.model.Producto;
import com.uade.e_commerce.repository.CarritoItemRepository;
import com.uade.e_commerce.repository.CategoriaRepository;
import com.uade.e_commerce.repository.PedidoItemRepository;
import com.uade.e_commerce.repository.ProductoRepository;
import com.uade.e_commerce.repository.ProductoSpecs;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final PedidoItemRepository pedidoItemRepository;
    private final CarritoItemRepository carritoItemRepository;

   
    

    public ProductoService(ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            PedidoItemRepository pedidoItemRepository,
            CarritoItemRepository carritoItemRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.pedidoItemRepository = pedidoItemRepository;
        this.carritoItemRepository = carritoItemRepository;
    }
    private static final Set<String> CAMPOS_ORDENABLES = Set.of("id", "nombre", "precio", "marca");

    public Page<ProductoResponseDTO> getProductos(String nombre, String marca,
                                              List<String> categoria, List<String> talle,
                                              List<String> color, Boolean enStock,
                                              Double precioMin, Double precioMax,
                                              Pageable pageable) {

    pageable.getSort().forEach(o -> {
        if (!CAMPOS_ORDENABLES.contains(o.getProperty())) {
            throw new IllegalArgumentException("Campo de orden inválido: " + o.getProperty());
        }
    });

    if (precioMin != null && precioMin < 0) {
        throw new IllegalArgumentException("precioMin no puede ser negativo");
    }
    if (precioMin != null && precioMax != null && precioMin > precioMax) {
        throw new IllegalArgumentException("precioMin no puede ser mayor que precioMax");
    }

    Specification<Producto> spec = Specification
            .where(ProductoSpecs.nombreContiene(nombre))
            .and(ProductoSpecs.marca(marca))
            .and(ProductoSpecs.categoriaNombreIn(categoria))
            .and(ProductoSpecs.talleIn(talle))
            .and(ProductoSpecs.colorIn(color))
            .and(ProductoSpecs.enStock(enStock))
            .and(ProductoSpecs.precioMin(precioMin))
            .and(ProductoSpecs.precioMax(precioMax));

    return productoRepository.findAll(spec, pageable).map(this::toResponseDTO);
}

    

    public ProductoResponseDTO crearProducto(ProductoRequestDTO dto) {
        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setMarca(dto.getMarca());
        producto.setCategoria(buscarCategoria(dto.getCategoriaId()));

        return toResponseDTO(productoRepository.save(producto));
    }

    public ProductoResponseDTO getProducto(Long id) {
        return toResponseDTO(buscarPorId(id));
    }

    public ProductoResponseDTO actualizarProducto(Long id, ProductoRequestDTO dto) {
        Producto producto = buscarPorId(id);
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setMarca(dto.getMarca());
        producto.setCategoria(buscarCategoria(dto.getCategoriaId()));

        return toResponseDTO(productoRepository.save(producto));
    }

    public void eliminarProducto(Long id) {
        Producto producto = buscarPorId(id);
        if (pedidoItemRepository.existsByVarianteProductoProductoId(id)) {
            throw new BusinessRuleException(
                    "No se puede eliminar el producto porque forma parte de pedidos ya realizados");
        }

        if (carritoItemRepository.existsByVarianteProductoProductoId(id)) {
            throw new BusinessRuleException(
                    "No se puede eliminar el producto porque alguna de sus variantes esta en el carrito de un cliente");
        }

        productoRepository.delete(producto);
    }

    private Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }

    private Categoria buscarCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada con id " + categoriaId));
    }

    private ProductoResponseDTO toResponseDTO(Producto producto) {
        CategoriaResponseDTO categoriaDTO = producto.getCategoria() == null ? null : new CategoriaResponseDTO(
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                producto.getCategoria().getDescripcion());

        List<VarianteProductoResponseDTO> variantesDTO = producto.getVariantes().stream()
                .map(v -> new VarianteProductoResponseDTO(v.getId(), v.getTalle(), v.getColor(), v.getStock()))
                .toList();

        return new ProductoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getMarca(),
                categoriaDTO,
                variantesDTO);
    }
}
