package com.petsalud.backendpetsalud;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentacionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void apiDocsEsPublicoYContieneCitasYMascotas() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("API Backend Clínica Veterinaria PetSalud"))
                .andExpect(jsonPath("$.paths['/api/citas'].get.summary").value("Listar todas las citas"))
                .andExpect(jsonPath("$.paths['/api/citas'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/mascotas'].get").exists())
                .andExpect(jsonPath("$.paths['/api/mascotas/{id}'].patch").exists())
                .andExpect(jsonPath("$.components.schemas.Cita").exists())
                .andExpect(jsonPath("$.components.schemas.Mascota").exists())
                .andExpect(jsonPath("$.components.schemas.ErrorResponse").exists())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"));
    }

    @Test
    void swaggerUiEsAccesibleSinAutenticacion() throws Exception {
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void endpointsDeNegocioRequierenAutenticacion() throws Exception {
        mockMvc.perform(get("/api/mascotas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void exportarDocumentacionOpenApi() throws Exception {
        MvcResult resultado = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode documento = objectMapper.readTree(resultado.getResponse().getContentAsString(StandardCharsets.UTF_8));
        Path destino = Path.of("docs", "openapi.json");
        Files.createDirectories(destino.getParent());
        Files.writeString(destino, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(documento), StandardCharsets.UTF_8);

        assertThat(destino).exists();
        assertThat(documento.path("paths").size()).isGreaterThan(0);
    }
}
