package com.uade.e_commerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uade.e_commerce.DTO.VarianteProducto.VarianteProductoRequestDTO;
import com.uade.e_commerce.DTO.VarianteProducto.VarianteProductoResponseDTO;
import com.uade.e_commerce.DTO.VarianteProducto.VarianteStockRequestDTO;
import com.uade.e_commerce.exception.ApiError;
import com.uade.e_commerce.service.VarianteProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos/{productoId}/variantes")
@Tag(name = "Variantes de Producto", description = "Gestión de talles, colores y stock por producto")
public class VarianteProductoController {

    private final VarianteProductoService varianteProductoService;

    VarianteProductoController(VarianteProductoService varianteProductoService) {
        this.varianteProductoService = varianteProductoService;
    }

    @GetMapping
    @SecurityRequirements
    @Operation(
            summary = "Listar variantes de un producto",
            description = "Obtiene todas las variantes (talle, color y stock) asociadas a un producto. Endpoint público."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de variantes obtenido correctamente",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = VarianteProductoResponseDTO.class)))),
            @ApiResponse(responseCode = "400", description = "ID de producto inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<List<VarianteProductoResponseDTO>> getVariantes(
            @Parameter(description = "ID del producto", example = "10", required = true) @PathVariable Long productoId) {
        return ResponseEntity.status(HttpStatus.OK).body(varianteProductoService.getVariantesDeProducto(productoId));
    }

    @GetMapping("/{varianteId}")
    @SecurityRequirements
    @Operation(
            summary = "Obtener variante por ID",
            description = "Devuelve el detalle de una variante específica de un producto. Endpoint público."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Variante encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = VarianteProductoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "ID de producto o variante inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto o variante no encontrados",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<VarianteProductoResponseDTO> getVariante(
            @Parameter(description = "ID del producto", example = "10", required = true) @PathVariable Long productoId,
            @Parameter(description = "ID de la variante", example = "101", required = true) @PathVariable Long varianteId) {
        return ResponseEntity.status(HttpStatus.OK).body(varianteProductoService.getVariante(productoId, varianteId));
    }

    @PostMapping
    @Operation(
            summary = "Agregar variante a un producto",
            description = "Crea una nueva combinación de talle, color y stock para un producto. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Variante creada correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = VarianteProductoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos (talle/color vacíos o stock negativo)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Ya existe una variante con el mismo talle y color para este producto",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Datos de la nueva variante",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = VarianteProductoRequestDTO.class),
                    examples = @ExampleObject(
                            name = "CrearVariante",
                            summary = "Ejemplo de alta de variante",
                            value = """
                                    {
                                      "talle": "L",
                                      "color": "Negro",
                                      "stock": 25
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<VarianteProductoResponseDTO> agregarVariante(
            @Parameter(description = "ID del producto", example = "10", required = true) @PathVariable Long productoId,
            @Valid @RequestBody VarianteProductoRequestDTO variante) {
        return ResponseEntity.status(HttpStatus.CREATED).body(varianteProductoService.agregarVariante(productoId, variante));
    }

    @PutMapping("/{varianteId}")
    @Operation(
            summary = "Actualizar variante",
            description = "Modifica talle, color y stock de una variante existente. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Variante actualizada correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = VarianteProductoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto o variante no encontrados",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto con otra variante de igual talle y color",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Datos actualizados de la variante",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = VarianteProductoRequestDTO.class),
                    examples = @ExampleObject(
                            name = "ActualizarVariante",
                            summary = "Ejemplo de modificación de variante",
                            value = """
                                    {
                                      "talle": "XL",
                                      "color": "Gris Melange",
                                      "stock": 18
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<VarianteProductoResponseDTO> actualizarVariante(
        @Parameter(description = "ID del producto", example = "10", required = true) @PathVariable Long productoId,
        @Parameter(description = "ID de la variante", example = "101", required = true) @PathVariable Long varianteId,
        @Valid @RequestBody VarianteProductoRequestDTO variante) {

        VarianteProductoResponseDTO actualizada = varianteProductoService.actualizarVariante(productoId, varianteId, variante);

        return ResponseEntity.status(HttpStatus.OK).body(actualizada);
    }

    @PutMapping("/{varianteId}/stock")
    @Operation(
            summary = "Actualizar stock de variante",
            description = "Actualiza únicamente la cantidad disponible en stock de una variante sin reenviar talle ni color. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock actualizado correctamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = VarianteProductoResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Stock nulo o negativo",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto o variante no encontrados",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Nuevo valor de stock",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = VarianteStockRequestDTO.class),
                    examples = @ExampleObject(
                            name = "ActualizarStock",
                            summary = "Ejemplo de actualización de stock",
                            value = """
                                    {
                                      "stock": 40
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<VarianteProductoResponseDTO> actualizarStock(
        @Parameter(description = "ID del producto", example = "10", required = true) @PathVariable Long productoId,
        @Parameter(description = "ID de la variante", example = "101", required = true) @PathVariable Long varianteId,
        @Valid @RequestBody VarianteStockRequestDTO stock) {

        VarianteProductoResponseDTO actualizada = varianteProductoService.actualizarStock(productoId, varianteId, stock);

        return ResponseEntity.status(HttpStatus.OK).body(actualizada);
    }

    @DeleteMapping("/{varianteId}")
    @Operation(
            summary = "Eliminar variante",
            description = "Elimina una variante de producto por su ID. Requiere rol **ADMIN**."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Variante eliminada correctamente"),
            @ApiResponse(responseCode = "400", description = "ID con formato inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: requiere rol ADMIN o CSRF inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Producto o variante no encontrados",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "No se puede eliminar porque está asociada a carritos o pedidos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> eliminarVariante(
            @Parameter(description = "ID del producto", example = "10", required = true) @PathVariable Long productoId,
            @Parameter(description = "ID de la variante a eliminar", example = "101", required = true) @PathVariable Long varianteId) {
        varianteProductoService.eliminarVariante(productoId, varianteId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}