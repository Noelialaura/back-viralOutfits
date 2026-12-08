package com.uade.e_commerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uade.e_commerce.DTO.Pedido.EstadoPedidoRequestDTO;
import com.uade.e_commerce.DTO.Pedido.PedidoRequestDTO;
import com.uade.e_commerce.DTO.Pedido.PedidoResponseDTO;
import com.uade.e_commerce.exception.ApiError;
import com.uade.e_commerce.model.EstadoPedido;
import com.uade.e_commerce.security.UsuarioAutenticado;
import com.uade.e_commerce.security.UsuarioDetails;
import com.uade.e_commerce.service.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Checkout, historial de pedidos y gestión de estados")
public class PedidoController {

	private final PedidoService pedidoService;

	public PedidoController(PedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	@PostMapping
	@Operation(
			summary = "Crear pedido (Checkout)",
			description = "Genera un pedido a partir de los ítems actuales del carrito del usuario autenticado, descuenta stock y vacía el carrito. Requiere rol **CLIENTE**."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Pedido creado exitosamente",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
			@ApiResponse(responseCode = "400", description = "Datos de pago o envío inválidos",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol CLIENTE o CSRF inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "409", description = "El carrito está vacío o no hay stock suficiente para algún ítem",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
	})
	@io.swagger.v3.oas.annotations.parameters.RequestBody(
			description = "Datos de pago y envío para confirmar la compra",
			required = true,
			content = @Content(
					mediaType = "application/json",
					schema = @Schema(implementation = PedidoRequestDTO.class),
					examples = @ExampleObject(
							name = "CheckoutPedido",
							summary = "Ejemplo de creación de pedido",
							value = """
									{
									  "metodoPago": "TARJETA_CREDITO",
									  "direccionEnvio": "Av. Rivadavia 16350, Haedo, Buenos Aires"
									}
									"""
					)
			)
	)
	public ResponseEntity<PedidoResponseDTO> crearPedido(
        @Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails,
        @Valid @RequestBody PedidoRequestDTO pedidoRequest) {

    	PedidoResponseDTO nuevoPedido = pedidoService.crearPedido(
            UsuarioAutenticado.obtenerId(usuarioDetails), 
            pedidoRequest
    );

    	return ResponseEntity.status(HttpStatus.CREATED).body(nuevoPedido);
	}

	@GetMapping
	@Operation(
			summary = "Listar todos los pedidos (ADMIN)",
			description = "Devuelve todos los pedidos del sistema con filtro opcional por `estado`. Requiere rol **ADMIN**."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Listado de pedidos obtenido correctamente",
					content = @Content(mediaType = "application/json",
							array = @ArraySchema(schema = @Schema(implementation = PedidoResponseDTO.class)))),
			@ApiResponse(responseCode = "400", description = "Valor de estado inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
	})
	public ResponseEntity<List<PedidoResponseDTO>> getPedidos(
			@Parameter(description = "Estado opcional para filtrar pedidos", example = "PENDIENTE")
			@RequestParam(required = false) EstadoPedido estado) {
		return ResponseEntity.status(HttpStatus.OK).body(pedidoService.getPedidos(estado));
	}

	@GetMapping("/mis-pedidos")
	@Operation(
			summary = "Listar mis pedidos",
			description = "Devuelve el historial de pedidos del usuario autenticado. Requiere rol **CLIENTE**."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Historial obtenido correctamente",
					content = @Content(mediaType = "application/json",
							array = @ArraySchema(schema = @Schema(implementation = PedidoResponseDTO.class)))),
			@ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol CLIENTE",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
	})
	public ResponseEntity<List<PedidoResponseDTO>> getMisPedidos(
			@Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails) {
		return ResponseEntity.status(HttpStatus.OK).body(pedidoService.getPedidosByUsuario(UsuarioAutenticado.obtenerId(usuarioDetails)));
	}

	@GetMapping("/{id}")
	@Operation(
			summary = "Obtener detalle de pedido",
			description = "Devuelve el detalle de un pedido por ID. El **ADMIN** puede consultar cualquier pedido; el **CLIENTE** solamente los propios."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Pedido encontrado",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
			@ApiResponse(responseCode = "400", description = "ID con formato inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "403", description = "Acceso denegado: el pedido pertenece a otro usuario",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "404", description = "Pedido no encontrado",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
	})
	public ResponseEntity<PedidoResponseDTO> getPedido(
			@Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails,
			@Parameter(description = "ID del pedido", example = "42", required = true) @PathVariable Long id) {
		return ResponseEntity.status(HttpStatus.OK).body(pedidoService.getPedido(id, UsuarioAutenticado.obtenerId(usuarioDetails),
				UsuarioAutenticado.esAdmin(usuarioDetails)));
	}

	@GetMapping("/usuario/{usuarioId}")
	@Operation(
			summary = "Listar pedidos por usuario (ADMIN)",
			description = "Obtiene todos los pedidos realizados por un usuario específico. Requiere rol **ADMIN**."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Listado obtenido correctamente",
					content = @Content(mediaType = "application/json",
							array = @ArraySchema(schema = @Schema(implementation = PedidoResponseDTO.class)))),
			@ApiResponse(responseCode = "400", description = "ID de usuario inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "404", description = "Usuario no encontrado",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
	})
	public ResponseEntity<List<PedidoResponseDTO>> getPedidosByUsuario(
			@Parameter(description = "ID del usuario", example = "2", required = true) @PathVariable Long usuarioId) {
		return ResponseEntity.status(HttpStatus.OK).body(pedidoService.getPedidosByUsuario(usuarioId));
	}

	@PutMapping("/{id}/estado")
	@Operation(
			summary = "Actualizar estado de pedido (ADMIN)",
			description = "Cambia el estado de un pedido (PENDIENTE, PAGADO, PREPARANDO, ENVIADO, ENTREGADO, CANCELADO). Requiere rol **ADMIN**."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Estado actualizado correctamente",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = PedidoResponseDTO.class))),
			@ApiResponse(responseCode = "400", description = "Estado inválido o nulo",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "404", description = "Pedido no encontrado",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "409", description = "Transición de estado no permitida",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
	})
	@io.swagger.v3.oas.annotations.parameters.RequestBody(
			description = "Nuevo estado del pedido",
			required = true,
			content = @Content(
					mediaType = "application/json",
					schema = @Schema(implementation = EstadoPedidoRequestDTO.class),
					examples = @ExampleObject(
							name = "ActualizarEstadoPedido",
							summary = "Ejemplo de cambio de estado",
							value = """
									{
									  "estadoPedido": "PAGADO"
									}
									"""
					)
			)
	)
	public ResponseEntity<PedidoResponseDTO> actualizarEstado(
			@Parameter(description = "ID del pedido", example = "42", required = true) @PathVariable Long id,
			@Valid @RequestBody EstadoPedidoRequestDTO pedidoRequest) {
		return ResponseEntity.status(HttpStatus.OK).body(pedidoService.actualizarEstado(id, pedidoRequest));
	}

	@DeleteMapping("/{id}")
	@Operation(
			summary = "Eliminar pedido (ADMIN)",
			description = "Elimina un pedido por su ID. Requiere rol **ADMIN**."
	)
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Pedido eliminado correctamente"),
			@ApiResponse(responseCode = "400", description = "ID con formato inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "404", description = "Pedido no encontrado",
					content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
	})
	public ResponseEntity<Void> eliminarPedido(
			@Parameter(description = "ID del pedido a eliminar", example = "42", required = true) @PathVariable Long id) {
		pedidoService.eliminarPedido(id);
		return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	}
}