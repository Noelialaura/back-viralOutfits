package com.uade.e_commerce.DTO.Pedido;

import com.uade.e_commerce.model.EstadoPedido;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "EstadoPedidoRequest", description = "Nuevo estado a asignar al pedido")
public class EstadoPedidoRequestDTO {

    @NotNull(message = "El estado del pedido es obligatorio")
    @Schema(description = "Estado destino del pedido", example = "PAGADO", requiredMode = Schema.RequiredMode.REQUIRED)
    private EstadoPedido estadoPedido;
}