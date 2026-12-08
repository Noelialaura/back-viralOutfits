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
@Schema(name = "CarritoItemUpdate", description = "Nueva cantidad para un ítem existente del carrito")
public class CarritoItemUpdateDTO {

    @NotNull(message = "La cantidad es obligatoria")
    @Positive(message = "La cantidad debe ser mayor a cero")
    @Schema(description = "Nueva cantidad de unidades (debe ser mayor a 0)", example = "3", minimum = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer cantidad;
}