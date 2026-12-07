package com.petsalud.backendpetsalud.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_SEGURIDAD = "basicAuth";
    public static final String RESPUESTA_NO_AUTENTICADO = "NoAutenticado";
    public static final String RESPUESTA_SIN_PERMISOS = "SinPermisos";

    @Bean
    public OpenAPI petsaludOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Backend Clínica Veterinaria PetSalud")
                        .version("1.0.0")
                        .description("Documentación de los microservicios REST de la Clínica Veterinaria PetSalud: "
                                + "gestión de citas, mascotas, expedientes clínicos, usuarios, productos, ventas, "
                                + "notificaciones y recompensas. Todos los endpoints, salvo el registro de usuarios, "
                                + "requieren autenticación HTTP Basic con el email y la contraseña del usuario.")
                        .contact(new Contact()
                                .name("Equipo Backend PetSalud")
                                .email("backend@petsalud.cl"))
                        .license(new License()
                                .name("Uso académico - Duoc UC")))
                .servers(List.of(new Server()
                        .url("http://localhost:8080")
                        .description("Servidor local de desarrollo")))
                .tags(List.of(
                        new Tag().name("Citas").description("Agenda y seguimiento de citas veterinarias"),
                        new Tag().name("Mascotas").description("Registro y mantención de las mascotas de cada propietario"),
                        new Tag().name("Expedientes médicos").description("Historial clínico de las mascotas"),
                        new Tag().name("Usuarios").description("Clientes, veterinarios y administradores"),
                        new Tag().name("Productos").description("Catálogo e inventario de la tienda"),
                        new Tag().name("Ventas").description("Ventas de productos a clientes"),
                        new Tag().name("Notificaciones").description("Avisos enviados a los usuarios"),
                        new Tag().name("Recompensas").description("Programa de puntos de fidelización")))
                .components(new Components()
                        .addSecuritySchemes(ESQUEMA_SEGURIDAD, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Usuario: email registrado. Contraseña: la definida al registrarse."))
                        .addResponses(RESPUESTA_NO_AUTENTICADO, new ApiResponse()
                                .description("No autenticado: faltan las credenciales o son incorrectas")
                                .content(new Content()))
                        .addResponses(RESPUESTA_SIN_PERMISOS, new ApiResponse()
                                .description("Acceso denegado: el rol del usuario no permite esta operación")
                                .content(new Content())))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_SEGURIDAD));
    }

    @Bean
    public OpenApiCustomizer respuestasDeSeguridadComunes() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(pathItem -> pathItem.readOperations().forEach(operacion -> {
                if (operacion.getResponses() == null
                        || (operacion.getSecurity() != null && operacion.getSecurity().isEmpty())) {
                    return;
                }
                operacion.getResponses().addApiResponse("401",
                        new ApiResponse().$ref("#/components/responses/" + RESPUESTA_NO_AUTENTICADO));
                operacion.getResponses().addApiResponse("403",
                        new ApiResponse().$ref("#/components/responses/" + RESPUESTA_SIN_PERMISOS));
            }));
        };
    }
}
