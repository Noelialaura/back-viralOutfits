package com.uade.e_commerce.DTO.VarianteProducto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "VarianteProductoResponse", description = "Detalle de una variante de producto")
public class VarianteProductoResponseDTO {

    @Schema(description = "Identificador único de la variante", example = "101")
    private Long id;

    @Schema(description = "Talle", example = "L")
    private String talle;

    @Schema(description = "Color", example = "Negro")
    private String color;

    @Schema(description = "Stock disponible", example = "25")
    private int stock;
}