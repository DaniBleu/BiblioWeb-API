package com.biblioweb.api;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void seededAdministratorCanLogin() throws Exception {
        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@biblioweb.local","motDePasse":"Admin#2026test"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.expireDansSecondes").value(3600));
    }

    @Test
    void registrationLoginAndIdentityUseTheIssuedToken() throws Exception {
        String email = "membre-" + UUID.randomUUID() + "@example.com";
        String motDePasse = "MotDePasse123";

        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"%s"}
                                """.formatted(email, motDePasse)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("MEMBRE"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());

        MvcResult connexion = mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","motDePasse":"%s"}
                                """.formatted(email, motDePasse)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.expireDansSecondes").value(3600))
                .andReturn();

        String token = JsonPath.read(connexion.getResponse().getContentAsString(), "$.token");
        mockMvc.perform(get("/api/auth/moi")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.roles[0]").value("MEMBRE"));
    }

    @Test
    void duplicateRegistrationConflictsAndInvalidCredentialsAreIndistinguishable() throws Exception {
        String email = "doublon-" + UUID.randomUUID() + "@example.com";
        String inscription = """
                {"email":"%s","motDePasse":"MotDePasse123"}
                """.formatted(email);

        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inscription))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inscription))
                .andExpect(status().isConflict());

        String mauvaisMotDePasse = """
                {"email":"%s","motDePasse":"MauvaisMotDePasse"}
                """.formatted(email);
        String emailInconnu = """
                {"email":"absent-%s@example.com","motDePasse":"MauvaisMotDePasse"}
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mauvaisMotDePasse))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou mot de passe incorrect"));

        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emailInconnu))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email ou mot de passe incorrect"));
    }
}
