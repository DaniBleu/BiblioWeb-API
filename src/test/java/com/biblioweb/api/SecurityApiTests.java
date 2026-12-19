package com.biblioweb.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void catalogueAndHealthRemainPublic() throws Exception {
        mockMvc.perform(get("/api/livres"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedMemberRouteReturnsProblemJsonWhenTokenIsMissing() throws Exception {
        mockMvc.perform(get("/api/membres"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Non authentifié"))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void invalidTokenReturnsProblemJson() throws Exception {
        mockMvc.perform(get("/api/auth/moi")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalide"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Non authentifié"));
    }

    @Test
    void memberCannotAccessAdministratorRoute() throws Exception {
        mockMvc.perform(get("/api/membres")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jetonPour("MEMBRE")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Accès refusé"))
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void administratorCanAccessMemberRoute() throws Exception {
        mockMvc.perform(get("/api/membres")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jetonPour("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void authenticatedIdentityComesFromTheToken() throws Exception {
        mockMvc.perform(get("/api/auth/moi")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jetonPour("MEMBRE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.roles[0]").value("MEMBRE"));
    }

    @Test
    void onlyAnAdministratorCanCreateBooks() throws Exception {
        String livre = """
                {
                  "titre": "Livre de test securite",
                  "auteur": "Auteur test",
                  "categorie": "Informatique",
                  "annee": 2026,
                  "disponible": true
                }
                """;

        mockMvc.perform(post("/api/livres")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jetonPour("MEMBRE"))
                        .contentType("application/json")
                        .content(livre))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(post("/api/livres")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + jetonPour("ADMIN"))
                        .contentType("application/json")
                        .content(livre))
                .andExpect(status().isCreated());
    }

    @Test
    void openApiDeclaresTheBearerAuthenticationScheme() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servers[0].url").value("/"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(jsonPath("$.security[0].bearerAuth").exists());
    }

    private String jetonPour(String role) {
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("biblioweb")
                .subject("test@example.com")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plusSeconds(600))
                .claim("roles", List.of(role))
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        )).getTokenValue();
    }
}
