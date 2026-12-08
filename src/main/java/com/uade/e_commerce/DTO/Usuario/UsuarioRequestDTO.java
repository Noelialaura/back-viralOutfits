package com.uade.e_commerce.DTO.Usuario;

import com.uade.e_commerce.model.Genero;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

@Data
@Schema(name = "UsuarioRequest", description = "Datos para registrar un nuevo usuario cliente")
public class UsuarioRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El nombre no puede contener los caracteres < o >")
    @Schema(description = "Nombre del usuario", example = "Valentina", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El apellido no puede contener los caracteres < o >")
    @Schema(description = "Apellido del usuario", example = "Gómez", requiredMode = Schema.RequiredMode.REQUIRED)
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato valido")
    @Schema(description = "Correo electrónico único", example = "valentina.gomez@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotBlank(message = "La contrasena es obligatoria")
    @Size(min = 6, message = "La contrasena debe tener al menos 6 caracteres")
    @Schema(description = "Contraseña (mínimo 6 caracteres)", example = "ViralOutfits2026!", minLength = 6, requiredMode = Schema.RequiredMode.REQUIRED)
    private String contrasena;

    @Pattern(regexp = "[^<>]*", message = "El telefono no puede contener los caracteres < o >")
    @Schema(description = "Teléfono de contacto", example = "+54 11 5555-1234")
    private String telefono;

    @Schema(description = "Fecha de nacimiento (no puede ser futura)", example = "2001-05-14")
    private LocalDate fechaNacimiento;

    @Schema(description = "Género del usuario", example = "FEMENINO")
    private Genero genero;
}