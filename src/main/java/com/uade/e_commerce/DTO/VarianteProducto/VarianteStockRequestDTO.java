package com.uade.e_commerce.DTO.VarianteProducto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "VarianteStockRequest", description = "Actualización exclusiva del stock de una variante")
public class VarianteStockRequestDTO {

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    @Schema(description = "Nuevo valor de stock disponible (mayor o igual a 0)", example = "40", minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stock;
}