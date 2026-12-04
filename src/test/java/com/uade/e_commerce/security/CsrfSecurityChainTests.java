package com.uade.e_commerce.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Locale;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.uade.e_commerce.Config.SecurityConfig;
import com.uade.e_commerce.controller.AuthController;
import com.uade.e_commerce.controller.ProductoController;
import com.uade.e_commerce.service.AuthService;
import com.uade.e_commerce.service.LoginResult;
import com.uade.e_commerce.service.ProductoService;
import com.uade.e_commerce.DTO.Usuario.LoginRequestDTO;
import com.uade.e_commerce.DTO.Usuario.UsuarioRequestDTO;
import com.uade.e_commerce.DTO.Usuario.UsuarioResponseDTO;
import com.uade.e_commerce.model.RolUsuario;
import com.uade.e_commerce.security.CustomUserDetailsService;
import com.uade.e_commerce.security.JwtService;

@WebMvcTest(
        controllers = { AuthController.class, ProductoController.class },
        properties = "jwt.expiration-ms=60000")
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        CsrfSecurityChainTests.TestBeans.class
})
class CsrfSecurityChainTests {

    private static final String CSRF_COOKIE = "XSRF-TOKEN";
    private static final String CSRF_HEADER = "X-XSRF-TOKEN";
    private static final String LOGIN_BODY =
            "{\"email\":\"client@example.test\",\"contrasena\":\"password123\"}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @BeforeEach
    void resetMocks() {
        reset(authService);
    }

    @Test
    void getWorksWithoutTokenAndCreatesReadableCsrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andReturn();

        String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.startsWith(CSRF_COOKIE + "="));
        assertFalse(setCookie.toLowerCase(Locale.ROOT).contains("httponly"));
        assertFalse(setCookie.toLowerCase(Locale.ROOT).contains("; secure"));
    }

    @Test
    void localOriginsCanSendCredentialedCsrfPreflights() throws Exception {
        for (String origin : List.of(
                "http://localhost:5173", "http://127.0.0.1:5173")) {
            mockMvc.perform(options("/auth/login")
                            .header("Origin", origin)
                            .header("Access-Control-Request-Method", "PATCH")
                            .header("Access-Control-Request-Headers", CSRF_HEADER))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", origin))
                    .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                    .andExpect(header().string("Access-Control-Allow-Methods", containsString("PATCH")))
                    .andExpect(header().string("Access-Control-Allow-Headers", containsString(CSRF_HEADER)));
        }
    }

    @Test
    void unsafeMethodsWithoutCsrfTokenAreForbidden() throws Exception {
        for (HttpMethod method : List.of(
                HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE)) {
            mockMvc.perform(request(method, "/auth/login"))
                    .andExpect(status().isForbidden());
        }

        mockMvc.perform(post("/auth/registro"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidCsrfTokenIsForbidden() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();

        mockMvc.perform(post("/auth/login")
                        .cookie(csrfCookie)
                        .header(CSRF_HEADER, "invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void validCsrfTokenAllowsLoginAndJwtCookieRemainsHttpOnly() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();
        when(authService.login(any(LoginRequestDTO.class)))
                .thenReturn(new LoginResult("test-jwt", usuario()));

        MvcResult result = mockMvc.perform(post("/auth/login")
                        .cookie(csrfCookie)
                        .header(CSRF_HEADER, csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_BODY))
                .andExpect(status().isOk())
                .andReturn();

        String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.contains("access_token=test-jwt"));
        assertTrue(setCookie.toLowerCase(Locale.ROOT).contains("httponly"));
        assertFalse(result.getResponse().getContentAsString().contains("test-jwt"));
    }

    @Test
    void validCsrfTokenAllowsRegistration() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();
        when(authService.registrar(any(UsuarioRequestDTO.class))).thenReturn(usuario());

        mockMvc.perform(post("/auth/registro")
                        .cookie(csrfCookie)
                        .header(CSRF_HEADER, csrfCookie.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Test\",\"apellido\":\"User\","
                                + "\"email\":\"new@example.test\","
                                + "\"contrasena\":\"password123\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void validCsrfTokenAllowsLogoutAndExpiresJwtCookie() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();

        MvcResult result = mockMvc.perform(post("/auth/logout")
                        .cookie(csrfCookie)
                        .header(CSRF_HEADER, csrfCookie.getValue())
                        .with(user("client@example.test").roles("CLIENTE")))
                .andExpect(status().isNoContent())
                .andReturn();

        String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);
        assertTrue(setCookie.contains("access_token="));
        assertTrue(setCookie.toLowerCase(Locale.ROOT).contains("httponly"));
        assertTrue(setCookie.contains("Max-Age=0"));
    }

    @Test
    void validTokenPassesCsrfFilterForPutPatchAndDelete() throws Exception {
        Cookie csrfCookie = obtainCsrfCookie();

        for (HttpMethod method : List.of(HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE)) {
            MockHttpServletRequestBuilder requestBuilder = request(method, "/auth/login")
                    .cookie(csrfCookie)
                    .header(CSRF_HEADER, csrfCookie.getValue());

            mockMvc.perform(requestBuilder)
                    .andExpect(status().isMethodNotAllowed());
        }
    }

    private Cookie obtainCsrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andReturn();
        String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertNotNull(setCookie);

        String cookiePair = setCookie.split(";", 2)[0];
        String value = cookiePair.substring(cookiePair.indexOf('=') + 1);
        return new Cookie(CSRF_COOKIE, value);
    }

    private UsuarioResponseDTO usuario() {
        return new UsuarioResponseDTO(
                1L, "Test", "User", "client@example.test", null, null, null, RolUsuario.CLIENTE);
    }

    @TestConfiguration
    @EnableWebSecurity
    static class TestBeans {

        @Bean
        AuthService authService() {
            return mock(AuthService.class);
        }

        @Bean
        ProductoService productoService() {
            return mock(ProductoService.class);
        }

        @Bean
        JwtService jwtService() {
            return mock(JwtService.class);
        }

        @Bean
        CustomUserDetailsService customUserDetailsService() {
            return mock(CustomUserDetailsService.class);
        }
    }
}
