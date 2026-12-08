package com.uade.e_commerce.DTO.Pedido;

import java.time.LocalDateTime;
import java.util.List;

import com.uade.e_commerce.model.EstadoPedido;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "PedidoResponse", description = "Detalle completo de un pedido realizado")
public class PedidoResponseDTO {

	@Schema(description = "Identificador único del pedido", example = "42")
	private Long id;

	@Schema(description = "ID del usuario que realizó la compra", example = "2")
	private Long usuarioId;

	@Schema(description = "Fecha y hora de creación del pedido", example = "2026-12-06T16:00:00")
	private LocalDateTime fecha;

	@Schema(description = "Método de pago utilizado", example = "TARJETA_CREDITO")
	private String metodoPago;

	@Schema(description = "Dirección de envío", example = "Av. Rivadavia 16350, Haedo, Buenos Aires")
	private String direccionEnvio;

	@Schema(description = "Monto total del pedido", example = "137980.0")
	private Double total;

	@Schema(description = "Estado actual del pedido", example = "PENDIENTE")
	private EstadoPedido estadoPedido;

	@Schema(description = "Ítems incluidos en el pedido")
	private List<PedidoItemResponseDTO> items;
}