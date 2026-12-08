package com.uade.e_commerce.Config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;

@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI viralOutfitsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Viral Outfits - E-Commerce API")
                        .version("1.0.0")
                        .description("""
                                API REST para el e-commerce de indumentaria **Viral Outfits** (UADE - Grupo 6).

                                ### Autenticación JWT (Bearer Token)
                                1. Iniciá sesión con `POST /auth/login` (usuario ADMIN inicial: `admin@uade.com` / `admin123`, o registrá un cliente con `POST /auth/registro`).
                                2. El endpoint `POST /auth/login` emite una cookie HttpOnly `access_token`, y el filtro de seguridad también acepta el header `Authorization: Bearer <token>`.
                                3. Para probar endpoints protegidos con token Bearer desde Swagger UI, hacé clic en **Authorize** e ingresá el token JWT (sin el prefijo `Bearer `).
                                4. La API utiliza protección CSRF basada en cookie (`XSRF-TOKEN` -> header `X-XSRF-TOKEN`), gestionada automáticamente por Swagger UI al ejecutar peticiones.
                                """)
                        .contact(new Contact()
                                .name("Grupo 6 - Jueves Noche (UADE)")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Servidor local de desarrollo")))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token JWT para autenticación Bearer. Ingresar solo el token (sin el prefijo 'Bearer ').")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .tags(List.of(
                        new Tag().name("Autenticación").description("Registro, inicio de sesión y cierre de sesión"),
                        new Tag().name("Usuarios").description("Consulta de perfil propio y administración de usuarios"),
                        new Tag().name("Categorías").description("Catálogo y administración de categorías de indumentaria"),
                        new Tag().name("Productos").description("Catálogo y administración de productos"),
                        new Tag().name("Variantes de Producto").description("Gestión de talles, colores y stock por producto"),
                        new Tag().name("Carrito").description("Gestión del carrito de compras del cliente y consultas administrativas"),
                        new Tag().name("Pedidos").description("Checkout, historial de pedidos y gestión de estados")));
    }
}