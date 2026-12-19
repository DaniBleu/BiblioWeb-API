package com.biblioweb.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MembreControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateUpdateAndDeleteMember() throws Exception {
        MvcResult creation = mockMvc.perform(post("/api/membres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Alice Test",
                                  "email": "alice@example.com",
                                  "anneeInscription": 2024
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Alice Test"))
                .andReturn();

        String location = creation.getResponse().getHeader("Location");
        assertNotNull(location);
        String membreUri = URI.create(location).getPath();

        mockMvc.perform(put(membreUri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "Alice Modifiee",
                                  "email": "alice.modifiee@example.com",
                                  "anneeInscription": 2025
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Alice Modifiee"));

        mockMvc.perform(delete(membreUri))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get(membreUri))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldListAllInvalidMemberFieldsInProblemDetail() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/membres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": " ",
                                  "email": "pas-une-adresse",
                                  "anneeInscription": 1999
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("\"status\":400"));
        assertTrue(response.contains("nom"));
        assertTrue(response.contains("email"));
        assertTrue(response.contains("anneeInscription"));
    }

    @Test
    void shouldReturnNotFoundForUnknownMember() throws Exception {
        mockMvc.perform(get("/api/membres/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Membre introuvable : 9999"));
    }

    @Test
    void shouldSearchMembersByPartialNameWithoutCaseSensitivity() throws Exception {
        mockMvc.perform(get("/api/membres").param("nom", "MARIE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Marie Martin"));
    }

    @Test
    void shouldExposeMemberOperationsInOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/membres'].get").exists())
                .andExpect(jsonPath("$.paths['/api/membres'].post").exists())
                .andExpect(jsonPath("$.paths['/api/membres/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/membres/{id}'].delete").exists());
    }
}
