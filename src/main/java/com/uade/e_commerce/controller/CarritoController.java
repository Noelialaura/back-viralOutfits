package com.uade.e_commerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uade.e_commerce.DTO.Carrito.CarritoItemRequestDTO;
import com.uade.e_commerce.DTO.Carrito.CarritoItemUpdateDTO;
import com.uade.e_commerce.DTO.Carrito.CarritoResponseDTO;
import com.uade.e_commerce.exception.ApiError;
import com.uade.e_commerce.model.Carrito;
import com.uade.e_commerce.security.UsuarioAutenticado;
import com.uade.e_commerce.security.UsuarioDetails;
import com.uade.e_commerce.service.CarritoService;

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
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Gestión del carrito de compras del cliente y consultas administrativas")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Listar todos los carritos (ADMIN)",
            description = "Devuelve todos los carritos registrados en el sistema. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de carritos obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CarritoResponseDTO.class)))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<List<CarritoResponseDTO>> getAll() {
        return ResponseEntity.ok(carritoService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Obtener carrito por ID (ADMIN)",
            description = "Consulta un carrito específico por su ID. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "ID con formato inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<CarritoResponseDTO> getByID(
            @Parameter(description = "ID del carrito", example = "5", required = true) @PathVariable Long id) {
        return ResponseEntity.ok(carritoService.getByID(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Crear carrito manualmente (ADMIN)",
            description = "Crea un carrito asociado a un usuario. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Carrito creado correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "El usuario ya posee un carrito o hay conflicto de integridad",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Entidad carrito con referencia al usuario propietario",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Carrito.class),
                    examples = @ExampleObject(
                            name = "CrearCarritoAdmin",
                            summary = "Ejemplo de creación de carrito",
                            value = """
                                    {
                                      "usuario": { "id": 2 },
                                      "fechaCreacion": "2026-12-06T16:00:00"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<CarritoResponseDTO> add(
            @RequestBody Carrito carrito) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(carritoService.add(carrito));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Eliminar carrito por ID (ADMIN)",
            description = "Elimina un carrito por su ID. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Carrito eliminado correctamente"),
            @ApiResponse(responseCode = "400", description = "ID con formato inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "ID del carrito a eliminar", example = "5", required = true) @PathVariable Long id) {
        carritoService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(
            summary = "Obtener mi carrito",
            description = "Devuelve el carrito de compras del usuario autenticado (lo crea automáticamente si aún no existe). Requiere rol **CLIENTE**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito obtenido correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol CLIENTE",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<CarritoResponseDTO> obtenerCarrito(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails) {

        CarritoResponseDTO carrito = carritoService.obtenerCarritoPorUsuario(
                UsuarioAutenticado.obtenerId(usuarioDetails));

        return ResponseEntity.ok(carrito);
    }

    @PostMapping("/items")
    @Operation(
            summary = "Agregar ítem al carrito",
            description = "Agrega una variante de producto al carrito del cliente autenticado o incrementa su cantidad. Requiere rol **CLIENTE**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ítem agregado al carrito",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos (cantidad <= 0 o variante nula)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol CLIENTE o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Variante de producto no encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente para la cantidad solicitada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Variante y cantidad a agregar",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = CarritoItemRequestDTO.class),
                    examples = @ExampleObject(
                            name = "AgregarItemCarrito",
                            summary = "Ejemplo para agregar un ítem al carrito",
                            value = """
                                    {
                                      "varianteProductoId": 101,
                                      "cantidad": 2
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<CarritoResponseDTO> agregarItem(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails,
            @Valid @RequestBody CarritoItemRequestDTO dto) {

        CarritoResponseDTO carrito = carritoService.agregarItem(
                UsuarioAutenticado.obtenerId(usuarioDetails), dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(carrito);
    }

    @PutMapping("/items/{itemId}")
    @Operation(
            summary = "Actualizar cantidad de un ítem",
            description = "Modifica la cantidad de un ítem dentro del carrito del cliente autenticado. Requiere rol **CLIENTE**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cantidad actualizada correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Cantidad inválida",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol CLIENTE o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ítem o carrito no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Nueva cantidad del ítem",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = CarritoItemUpdateDTO.class),
                    examples = @ExampleObject(
                            name = "ActualizarCantidadItem",
                            summary = "Ejemplo de actualización de cantidad",
                            value = """
                                    {
                                      "cantidad": 3
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<CarritoResponseDTO> actualizarCantidad(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails,
            @Parameter(description = "ID del ítem en el carrito", example = "15", required = true) @PathVariable Long itemId,
            @Valid @RequestBody CarritoItemUpdateDTO dto) {

        CarritoResponseDTO carrito = carritoService.actualizarCantidadItem(
                UsuarioAutenticado.obtenerId(usuarioDetails), itemId, dto);

        return ResponseEntity.ok(carrito);
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(
            summary = "Eliminar ítem del carrito",
            description = "Quita un ítem específico del carrito del cliente autenticado. Requiere rol **CLIENTE**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ítem eliminado; devuelve el carrito actualizado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "ID de ítem inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol CLIENTE o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Ítem o carrito no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<CarritoResponseDTO> eliminarItem(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails,
            @Parameter(description = "ID del ítem a eliminar", example = "15", required = true) @PathVariable Long itemId) {

        CarritoResponseDTO carrito = carritoService.eliminarItem(
                UsuarioAutenticado.obtenerId(usuarioDetails), itemId);

        return ResponseEntity.ok(carrito);
    }

    @DeleteMapping
    @Operation(
            summary = "Vaciar carrito",
            description = "Elimina todos los ítems del carrito del cliente autenticado. Requiere rol **CLIENTE**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito vaciado correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CarritoResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol CLIENTE o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<CarritoResponseDTO> vaciarCarrito(
            @Parameter(hidden = true) @AuthenticationPrincipal UsuarioDetails usuarioDetails) {

        CarritoResponseDTO carrito = carritoService.vaciarCarrito(
                UsuarioAutenticado.obtenerId(usuarioDetails));

        return ResponseEntity.ok(carrito);
    }
}