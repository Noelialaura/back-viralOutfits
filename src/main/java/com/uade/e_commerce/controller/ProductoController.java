package com.uade.e_commerce.controller;

import java.util.List;


import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;

import com.uade.e_commerce.DTO.Producto.ProductoRequestDTO;
import com.uade.e_commerce.DTO.Producto.ProductoResponseDTO;
import com.uade.e_commerce.service.ProductoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
public ResponseEntity<Page<ProductoResponseDTO>> getProductos(
        @RequestParam(required = false) String nombre,
        @RequestParam(required = false) String marca,
        @RequestParam(required = false) List<String> categoria,
        @RequestParam(required = false) List<String> talle,
        @RequestParam(required = false) List<String> color,
        @RequestParam(required = false) Boolean enStock,
        @RequestParam(required = false) Double precioMin,
        @RequestParam(required = false) Double precioMax,
        @PageableDefault(size = 9, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {

    return ResponseEntity.ok(productoService.getProductos(
            nombre, marca, categoria, talle, color, enStock, precioMin, precioMax, pageable));
}
    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crearProducto(@Valid @RequestBody ProductoRequestDTO producto) {
        ProductoResponseDTO creado = productoService.crearProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> getProductoById(@PathVariable Long id) {
        ProductoResponseDTO producto = productoService.getProducto(id);
        return ResponseEntity.status(HttpStatus.OK).body(producto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizarProducto(@PathVariable Long id,
            @Valid @RequestBody ProductoRequestDTO producto) {
        ProductoResponseDTO actualizado = productoService.actualizarProducto(id, producto);
        return ResponseEntity.status(HttpStatus.OK).body(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
