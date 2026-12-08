package com.uade.e_commerce.exception;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "ApiError", description = "Estructura estándar de respuesta ante errores HTTP de la API")
public class ApiError {

    @Schema(description = "Fecha y hora en que ocurrió el error", example = "2026-12-06T16:05:00")
    private LocalDateTime timestamp;

    @Schema(description = "Código de estado HTTP", example = "400")
    private int status;

    @Schema(description = "Descripción del estado HTTP", example = "Bad Request")
    private String error;

    @Schema(description = "Mensaje descriptivo del error", example = "Error de validacion en los datos enviados")
    private String message;

    @Schema(description = "Ruta del endpoint que generó el error", example = "/api/productos")
    private String path;

    @Schema(description = "Lista de errores de validación por campo (cuando aplica)", example = "[\"nombre: El nombre es obligatorio\"]")
    private List<String> detalles;
}