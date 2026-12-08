package com.uade.e_commerce.DTO.Usuario;

import com.uade.e_commerce.model.Genero;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "UsuarioUpdate", description = "Datos permitidos para actualizar un usuario existente")
public class UsuarioUpdateDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El nombre no puede contener los caracteres < o >")
    @Schema(description = "Nombre actualizado del usuario", example = "Valentina", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Pattern(regexp = "[^<>]*", message = "El apellido no puede contener los caracteres < o >")
    @Schema(description = "Apellido actualizado del usuario", example = "Gómez", requiredMode = Schema.RequiredMode.REQUIRED)
    private String apellido;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato valido")
    @Schema(description = "Correo electrónico actualizado", example = "valentina.gomez@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(description = "Género actualizado", example = "FEMENINO")
    private Genero genero;
}