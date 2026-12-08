package com.uade.e_commerce.DTO.Carrito;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CarritoItemRequest", description = "Datos para agregar un ítem al carrito del usuario autenticado")
public class CarritoItemRequestDTO {

    @NotNull(message = "El id de la variante del producto es obligatorio")
    @Schema(description = "ID de la variante de producto (talle/color) a agregar", example = "101", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long varianteProductoId;

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a cero")
    @Schema(description = "Cantidad de unidades (debe ser mayor a 0)", example = "2", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;
}