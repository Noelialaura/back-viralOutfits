package com.uade.e_commerce.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.uade.e_commerce.Config.SecurityConfig;
import com.uade.e_commerce.DTO.Categoria.CategoriaResponseDTO;
import com.uade.e_commerce.DTO.Producto.ProductoRequestDTO;
import com.uade.e_commerce.DTO.Producto.ProductoResponseDTO;
import com.uade.e_commerce.security.CustomUserDetailsService;
import com.uade.e_commerce.security.JwtAuthenticationEntryPoint;
import com.uade.e_commerce.security.JwtAuthenticationFilter;
import com.uade.e_commerce.security.JwtService;
import com.uade.e_commerce.security.RestAccessDeniedHandler;
import com.uade.e_commerce.service.ProductoService;

/**
 * Tests de integracion de la capa web de productos: levantan el ProductoController junto con
 * la configuracion real de Spring Security y el GlobalExceptionHandler, y mockean solo el
 * service. Verifican codigos HTTP, permisos por rol, validaciones y el formato ApiError.
 */
@WebMvcTest(controllers = ProductoController.class, properties = "jwt.expiration-ms=60000")
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        ProductoControllerTest.SeguridadDeTest.class
})
class ProductoControllerTest {

    private static final String BODY_VALIDO =
            "{\"nombre\":\"Remera oversize\",\"descripcion\":\"Algodon\",\"precio\":15000,"
                    + "\"marca\":\"Viral\",\"categoriaId\":1}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @DisplayName("Crear producto sin estar autenticado devuelve 401")
    void crearProductoSinAutenticarDevuelve401() throws Exception {
        mockMvc.perform(post("/api/productos").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY_VALIDO))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(productoService);
    }

    @Test
    @DisplayName("Un CLIENTE no puede crear productos: 403")
    void crearProductoComoClienteDevuelve403() throws Exception {
        mockMvc.perform(post("/api/productos").with(csrf())
                        .with(user("cliente@viral.test").roles("CLIENTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY_VALIDO))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productoService);
    }

    @Test
    @DisplayName("Un ADMIN crea un producto valido: 201 con el producto creado")
    void crearProductoComoAdminDevuelve201() throws Exception {
        when(productoService.crearProducto(any(ProductoRequestDTO.class)))
                .thenReturn(productoDTO(10L, "Remera oversize"));

        mockMvc.perform(post("/api/productos").with(csrf())
                        .with(user("admin@viral.test").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BODY_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.nombre").value("Remera oversize"));
    }

    @Test
    @DisplayName("Crear producto con datos invalidos devuelve 400 con el detalle de cada campo")
    void crearProductoInvalidoDevuelve400() throws Exception {
        String bodyInvalido = "{\"nombre\":\"\",\"precio\":-5,\"categoriaId\":null}";

        mockMvc.perform(post("/api/productos").with(csrf())
                        .with(user("admin@viral.test").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Error de validacion en los datos enviados"))
                .andExpect(jsonPath("$.detalles", hasItem("precio: El precio debe ser mayor a cero")))
                .andExpect(jsonPath("$.detalles", hasItem("categoriaId: La categoria es obligatoria")))
                .andExpect(jsonPath("$.detalles", hasItem("nombre: El nombre es obligatorio")));

        verifyNoInteractions(productoService);
    }

    /**
     * En Spring Boot 4 el slice @WebMvcTest no incluye la autoconfiguracion de Spring Security,
     * por eso se habilita aca para que se aplique el SecurityFilterChain real del proyecto.
     */
    @TestConfiguration
    @EnableWebSecurity
    static class SeguridadDeTest {
    }

    private static ProductoResponseDTO productoDTO(Long id, String nombre) {
        return new ProductoResponseDTO(id, nombre, "Algodon", 15000.0, "Viral",
                new CategoriaResponseDTO(1L, "Remeras", null), List.of());
    }
}
