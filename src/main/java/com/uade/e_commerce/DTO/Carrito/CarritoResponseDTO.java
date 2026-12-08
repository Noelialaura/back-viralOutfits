package com.uade.e_commerce.DTO.Carrito;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CarritoResponse", description = "Estado completo del carrito de compras")
public class CarritoResponseDTO {

    @Schema(description = "Identificador único del carrito", example = "5")
    private Long id;

    @Schema(description = "ID del usuario propietario del carrito", example = "2")
    private Long usuarioId;

    @Schema(description = "Fecha y hora de creación del carrito", example = "2026-12-06T15:30:00")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Lista de ítems actualmente en el carrito")
    private List<CarritoItemResponseDTO> items;

    @Schema(description = "Monto total del carrito", example = "137980.0")
    private Double total;
}