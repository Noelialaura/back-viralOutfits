package com.uade.e_commerce.DTO.Usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(name = "LoginRequest", description = "Credenciales requeridas para iniciar sesión")
public class LoginRequestDTO {

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email debe tener un formato valido")
    @Schema(description = "Correo electrónico registrado del usuario", example = "admin@uade.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotBlank(message = "La contrasena es obligatoria")
    @Schema(description = "Contraseña de acceso del usuario", example = "admin123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String contrasena;
}