package com.uade.e_commerce.controller;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.uade.e_commerce.DTO.Usuario.LoginRequestDTO;
import com.uade.e_commerce.DTO.Usuario.UsuarioRequestDTO;
import com.uade.e_commerce.DTO.Usuario.UsuarioResponseDTO;
import com.uade.e_commerce.exception.ApiError;
import com.uade.e_commerce.service.AuthService;
import com.uade.e_commerce.service.LoginResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y cierre de sesión")
public class AuthController {

    private final AuthService authService;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @SecurityRequirements
    @Operation(
            summary = "Registrar nuevo cliente",
            description = "Crea un nuevo usuario con rol CLIENTE. Endpoint público (requiere token CSRF válido en cookie/header)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos, email ya registrado o fecha de nacimiento futura",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Token CSRF faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Datos del usuario a registrar",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UsuarioRequestDTO.class),
                    examples = @ExampleObject(
                            name = "RegistroCliente",
                            summary = "Ejemplo de registro de cliente",
                            value = """
                                    {
                                      "nombre": "Valentina",
                                      "apellido": "Gómez",
                                      "email": "valentina.gomez@example.com",
                                      "contrasena": "ViralOutfits2026!",
                                      "telefono": "+54 11 5555-1234",
                                      "fechaNacimiento": "2001-05-14",
                                      "genero": "FEMENINO"
                                    }
                                    """
                    )
            )
    )
    public ResponseEntity<UsuarioResponseDTO> registrar(
            @Valid @RequestBody UsuarioRequestDTO dto) {

        UsuarioResponseDTO usuario = authService.registrar(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(
            summary = "Iniciar sesión",
            description = "Autentica al usuario por email y contraseña. Emite la cookie HttpOnly `access_token` con el JWT y devuelve los datos del usuario."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inicio de sesión exitoso (establece cookie HttpOnly access_token)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = UsuarioResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Formato de email inválido o campos obligatorios vacíos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Email o contraseña incorrectos",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Token CSRF faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Credenciales de acceso",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = LoginRequestDTO.class),
                    examples = {
                            @ExampleObject(
                                    name = "LoginAdmin",
                                    summary = "Administrador inicial",
                                    value = """
                                            {
                                              "email": "admin@uade.com",
                                              "contrasena": "admin123"
                                            }
                                            """
                            ),
                            @ExampleObject(
                                    name = "LoginCliente",
                                    summary = "Cliente registrado",
                                    value = """
                                            {
                                              "email": "valentina.gomez@example.com",
                                              "contrasena": "ViralOutfits2026!"
                                            }
                                            """
                            )
                    }
            )
    )
    public ResponseEntity<UsuarioResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO dto) {

        LoginResult resultado = authService.login(dto);

        ResponseCookie cookie = ResponseCookie.from(
                "access_token",
                resultado.token()
        )
                .httpOnly(true)
                .secure(false) // Desarrollo local HTTP. En producción debe ser true.
                .path("/")
                .maxAge(Duration.ofMillis(expirationMs))
                .sameSite("Lax")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(resultado.usuario());
    }

    @PostMapping("/logout")
    @Operation(
            summary = "Cerrar sesión",
            description = "Expira la cookie HttpOnly `access_token` del usuario autenticado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Sesión cerrada exitosamente"),
            @ApiResponse(responseCode = "401", description = "Usuario no autenticado",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "403", description = "Token CSRF faltante o inválido",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> logout() {

        ResponseCookie cookie = ResponseCookie.from("access_token", "")
                .httpOnly(true)
                .secure(false) // Desarrollo local HTTP.
                .path("/")
                .maxAge(Duration.ZERO)
                .sameSite("Lax")
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .build();
    }
}