package com.uade.e_commerce.DTO.Producto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "ProductoRequest", description = "Datos requeridos para crear o actualizar un producto")
public class ProductoRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El nombre no puede contener los caracteres < o >")
    @Schema(description = "Nombre del producto", example = "Hoodie Oversize Heavyweight", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Pattern(regexp = "[^<>]*", message = "La descripcion no puede contener los caracteres < o >")
    @Schema(description = "Descripción detallada de la prenda", example = "Buzo canguro de algodón peinado 400g con capucha doble")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a cero")
    @Schema(description = "Precio unitario en pesos (debe ser mayor a 0)", example = "68990.0", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double precio;

    @Pattern(regexp = "[^<>]*", message = "La marca no puede contener los caracteres < o >")
    @Schema(description = "Marca o línea de indumentaria", example = "Viral Street")
    private String marca;

    @NotNull(message = "La categoria es obligatoria")
    @Schema(description = "ID de la categoría a la que pertenece el producto", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long categoriaId;
}