package com.uade.e_commerce.DTO.Pedido;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PedidoRequest", description = "Datos de pago y envío para confirmar el checkout del carrito")
public class PedidoRequestDTO {

    @NotBlank(message = "El metodo de pago es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El metodo de pago no puede contener los caracteres < o >")
    @Schema(description = "Método de pago elegido", example = "TARJETA_CREDITO", requiredMode = Schema.RequiredMode.REQUIRED)
    private String metodoPago;

    @NotBlank(message = "La direccion de envio es obligatoria")
    @Pattern(regexp = "[^<>]*", message = "La direccion de envio no puede contener los caracteres < o >")
    @Schema(description = "Dirección completa de entrega", example = "Av. Rivadavia 16350, Haedo, Buenos Aires", requiredMode = Schema.RequiredMode.REQUIRED)
    private String direccionEnvio;
}