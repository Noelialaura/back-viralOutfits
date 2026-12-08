package com.uade.e_commerce.DTO.Producto;

import java.util.List;

import com.uade.e_commerce.DTO.Categoria.CategoriaResponseDTO;
import com.uade.e_commerce.DTO.VarianteProducto.VarianteProductoResponseDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "ProductoResponse", description = "Detalle completo de un producto con su categoría y variantes")
public class ProductoResponseDTO {

    @Schema(description = "Identificador único del producto", example = "10")
    private Long id;

    @Schema(description = "Nombre del producto", example = "Hoodie Oversize Heavyweight")
    private String nombre;

    @Schema(description = "Descripción del producto", example = "Buzo canguro de algodón peinado 400g con capucha doble")
    private String descripcion;

    @Schema(description = "Precio unitario", example = "68990.0")
    private Double precio;

    @Schema(description = "Marca del producto", example = "Viral Street")
    private String marca;

    @Schema(description = "Categoría asociada")
    private CategoriaResponseDTO categoria;

    @Schema(description = "Lista de variantes (talle, color y stock) disponibles")
    private List<VarianteProductoResponseDTO> variantes;
}