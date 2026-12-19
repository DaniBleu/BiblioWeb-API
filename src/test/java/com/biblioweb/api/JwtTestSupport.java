package com.biblioweb.api;

import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.util.List;

public final class JwtTestSupport {

    private JwtTestSupport() {
    }

    public static MockHttpServletRequestBuilder authentifier(
            MockHttpServletRequestBuilder request,
            JwtEncoder encoder,
            String role
    ) {
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("biblioweb")
                .subject("test@example.com")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plusSeconds(600))
                .claim("roles", List.of(role))
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        )).getTokenValue();
        return request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
    }
}
