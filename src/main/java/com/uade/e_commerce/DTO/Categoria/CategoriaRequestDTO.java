package com.uade.e_commerce.DTO.Categoria;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CategoriaRequest", description = "Datos para crear o actualizar una categoría de productos")
public class CategoriaRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El nombre no puede contener los caracteres < o >")
    @Schema(description = "Nombre único de la categoría", example = "Buzos y Hoodies", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Pattern(regexp = "[^<>]*", message = "La descripcion no puede contener los caracteres < o >")
    @Schema(description = "Descripción breve de la categoría", example = "Buzos oversize, hoodies estampados y camperas urbanas")
    private String descripcion;
}