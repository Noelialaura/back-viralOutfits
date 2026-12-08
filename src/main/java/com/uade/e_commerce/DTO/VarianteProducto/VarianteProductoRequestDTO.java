package com.uade.e_commerce.DTO.VarianteProducto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "VarianteProductoRequest", description = "Datos para crear o actualizar una variante de producto (talle, color y stock)")
public class VarianteProductoRequestDTO {

    @NotBlank(message = "El talle es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El talle no puede contener los caracteres < o >")
    @Schema(description = "Talle de la variante", example = "L", requiredMode = Schema.RequiredMode.REQUIRED)
    private String talle;

    @NotBlank(message = "El color es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El color no puede contener los caracteres < o >")
    @Schema(description = "Color de la variante", example = "Negro", requiredMode = Schema.RequiredMode.REQUIRED)
    private String color;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    @Schema(description = "Cantidad disponible en stock (mayor o igual a 0)", example = "25", minimum = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stock;
}