package com.biblioweb.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static com.biblioweb.api.JwtTestSupport.authentifier;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class EmpruntControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void shouldCreateBorrowAndMakeBookUnavailable() throws Exception {
        MvcResult result = mockMvc.perform(authentifier(post("/api/emprunts"), jwtEncoder, "MEMBRE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "livreId": 4,
                                  "membreId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.livreId").value(4))
                .andExpect(jsonPath("$.membreId").value(1))
                .andExpect(jsonPath("$.dateEmprunt").value(LocalDate.now().toString()))
                .andReturn();

        assertNotNull(result.getResponse().getHeader("Location"));

        mockMvc.perform(get("/api/livres/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(false));

        mockMvc.perform(authentifier(post("/api/emprunts"), jwtEncoder, "MEMBRE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "livreId": 4,
                                  "membreId": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Le livre 4 est déjà emprunté"));

        mockMvc.perform(authentifier(get("/api/emprunts"), jwtEncoder, "MEMBRE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].livreId", hasItem(4)));

        String empruntUri = result.getResponse().getHeader("Location");
        mockMvc.perform(authentifier(put(empruntUri + "/retour"), jwtEncoder, "MEMBRE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dateRetour").value(LocalDate.now().toString()));

        mockMvc.perform(get("/api/livres/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible").value(true));

        mockMvc.perform(authentifier(put(empruntUri + "/retour"), jwtEncoder, "MEMBRE"))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundForUnknownBookOrMember() throws Exception {
        mockMvc.perform(authentifier(post("/api/emprunts"), jwtEncoder, "MEMBRE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "livreId": 9999,
                                  "membreId": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Livre introuvable : 9999"));

        mockMvc.perform(authentifier(post("/api/emprunts"), jwtEncoder, "MEMBRE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "livreId": 1,
                                  "membreId": 9999
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Membre introuvable : 9999"));
    }

    @Test
    void shouldEnforceTheThreeActiveBorrowLimit() throws Exception {
        for (long livreId : new long[]{1, 3, 5}) {
            mockMvc.perform(authentifier(post("/api/emprunts"), jwtEncoder, "MEMBRE")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "livreId": %d,
                                      "membreId": 3
                                    }
                                    """.formatted(livreId)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(authentifier(post("/api/emprunts"), jwtEncoder, "MEMBRE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "livreId": 6,
                                  "membreId": 3
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Le membre 3 a atteint la limite de 3 emprunts actifs"));
    }

    @Test
    void shouldRejectMissingIdentifiers() throws Exception {
        MvcResult result = mockMvc.perform(authentifier(post("/api/emprunts"), jwtEncoder, "MEMBRE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "livreId": null,
                                  "membreId": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        assertTrue(response.contains("livreId"));
        assertTrue(response.contains("membreId"));
    }
}
