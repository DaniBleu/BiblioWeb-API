package com.biblioweb.api.controller;

import com.biblioweb.api.model.ConnexionRequest;
import com.biblioweb.api.model.IdentiteResponse;
import com.biblioweb.api.model.InscriptionRequest;
import com.biblioweb.api.model.TokenResponse;
import com.biblioweb.api.model.UtilisateurResponse;
import com.biblioweb.api.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Inscription et connexion")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse inscription(@Valid @RequestBody InscriptionRequest requete) {
        return service.inscrire(requete);
    }

    @PostMapping("/connexion")
    public TokenResponse connexion(@Valid @RequestBody ConnexionRequest requete) {
        return service.connecter(requete);
    }

    @GetMapping("/moi")
    public IdentiteResponse moi(@AuthenticationPrincipal Jwt jwt) {
        return new IdentiteResponse(jwt.getSubject(), jwt.getClaimAsStringList("roles"));
    }
}
