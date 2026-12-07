package com.uade.e_commerce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.uade.e_commerce.DTO.Usuario.LoginRequestDTO;
import com.uade.e_commerce.DTO.Usuario.UsuarioRequestDTO;
import com.uade.e_commerce.DTO.Usuario.UsuarioResponseDTO;
import com.uade.e_commerce.exception.ArgumentInvalidException;
import com.uade.e_commerce.exception.InvalidCredentialsException;
import com.uade.e_commerce.model.RolUsuario;
import com.uade.e_commerce.model.Usuario;
import com.uade.e_commerce.repository.UsuarioRepository;
import com.uade.e_commerce.security.JwtService;

/**
 * Tests unitarios de AuthService: registro y login con el repositorio, el encoder
 * de contrasenas y el JwtService mockeados.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Registrar guarda la contrasena encriptada y asigna rol CLIENTE")
    void registrarGuardaContrasenaEncriptadaYRolCliente() {
        UsuarioRequestDTO dto = registro("nueva@viral.test", LocalDate.of(2000, 5, 10));
        when(usuarioRepository.existsByEmail("nueva@viral.test")).thenReturn(false);
        when(passwordEncoder.encode("secreta123")).thenReturn("HASH");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(7L);
            return u;
        });

        UsuarioResponseDTO respuesta = authService.registrar(dto);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(captor.capture());
        assertThat(captor.getValue().getContrasena()).isEqualTo("HASH");
        assertThat(captor.getValue().getRol()).isEqualTo(RolUsuario.CLIENTE);
        assertThat(respuesta.getId()).isEqualTo(7L);
        assertThat(respuesta.getEmail()).isEqualTo("nueva@viral.test");
    }

    @Test
    @DisplayName("Registrar con un email ya existente lanza ArgumentInvalidException")
    void registrarEmailDuplicadoLanzaError() {
        when(usuarioRepository.existsByEmail("repetido@viral.test")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(registro("repetido@viral.test", null)))
                .isInstanceOf(ArgumentInvalidException.class)
                .hasMessage("El email ya se encuentra registrado");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("Login con credenciales correctas devuelve el token y los datos del usuario")
    void loginCorrectoDevuelveToken() {
        Usuario usuario = usuario(3L, "cliente@viral.test", "HASH");
        when(usuarioRepository.findByEmail("cliente@viral.test")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("secreta123", "HASH")).thenReturn(true);
        when(jwtService.generarToken(3L, "cliente@viral.test", RolUsuario.CLIENTE)).thenReturn("jwt-de-prueba");

        LoginResult resultado = authService.login(login("cliente@viral.test", "secreta123"));

        assertThat(resultado.token()).isEqualTo("jwt-de-prueba");
        assertThat(resultado.usuario().getId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("Login con contrasena incorrecta lanza InvalidCredentialsException y no genera token")
    void loginContrasenaIncorrectaLanza401() {
        Usuario usuario = usuario(3L, "cliente@viral.test", "HASH");
        when(usuarioRepository.findByEmail("cliente@viral.test")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("mala", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(login("cliente@viral.test", "mala")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Email o contraseña incorrectos");

        verify(jwtService, never()).generarToken(anyLong(), anyString(), any());
    }

    private static UsuarioRequestDTO registro(String email, LocalDate fechaNacimiento) {
        UsuarioRequestDTO dto = new UsuarioRequestDTO();
        dto.setNombre("Ana");
        dto.setApellido("Perez");
        dto.setEmail(email);
        dto.setContrasena("secreta123");
        dto.setFechaNacimiento(fechaNacimiento);
        return dto;
    }

    private static LoginRequestDTO login(String email, String contrasena) {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(email);
        dto.setContrasena(contrasena);
        return dto;
    }

    private static Usuario usuario(Long id, String email, String hash) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setEmail(email);
        usuario.setContrasena(hash);
        usuario.setRol(RolUsuario.CLIENTE);
        return usuario;
    }
}
