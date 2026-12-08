package com.uade.e_commerce.DTO.Categoria;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CategoriaResponse", description = "Información de una categoría de indumentaria")
public class CategoriaResponseDTO {

    @Schema(description = "Identificador único de la categoría", example = "1")
    private Long id;

    @Schema(description = "Nombre de la categoría", example = "Buzos y Hoodies")
    private String nombre;

    @Schema(description = "Descripción de la categoría", example = "Buzos oversize, hoodies estampados y camperas urbanas")
    private String descripcion;
}