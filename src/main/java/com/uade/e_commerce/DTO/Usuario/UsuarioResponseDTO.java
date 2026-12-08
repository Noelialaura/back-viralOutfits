package com.uade.e_commerce.DTO.Usuario;

import java.time.LocalDate;

import com.uade.e_commerce.model.RolUsuario;
import com.uade.e_commerce.model.Genero;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(name = "UsuarioResponse", description = "Datos públicos del usuario devueltos por la API")
public class UsuarioResponseDTO {

    @Schema(description = "Identificador único del usuario", example = "1")
    private Long id;

    @Schema(description = "Nombre del usuario", example = "Valentina")
    private String nombre;

    @Schema(description = "Apellido del usuario", example = "Gómez")
    private String apellido;

    @Schema(description = "Correo electrónico del usuario", example = "valentina.gomez@example.com")
    private String email;

    @Schema(description = "Teléfono de contacto", example = "+54 11 5555-1234")
    private String telefono;

    @Schema(description = "Fecha de nacimiento", example = "2001-05-14")
    private LocalDate fechaNacimiento;

    @Schema(description = "Género del usuario", example = "FEMENINO")
    private Genero genero;

    @Schema(description = "Rol asignado en la plataforma", example = "CLIENTE")
    private RolUsuario rol;
}