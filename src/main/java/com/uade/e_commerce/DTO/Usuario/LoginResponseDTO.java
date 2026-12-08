package com.uade.e_commerce.DTO.Usuario;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(name = "LoginResponse", description = "Respuesta de autenticación con token y datos del usuario")
public class LoginResponseDTO {

    @Schema(description = "Mensaje de confirmación", example = "Inicio de sesión exitoso")
    private String mensaje;

    @Schema(description = "Token JWT generado", example = "eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "Datos del usuario autenticado")
    private UsuarioResponseDTO usuario;
}