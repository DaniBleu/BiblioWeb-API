package com.biblioweb.api.model;

public record TokenResponse(String token, String type, long expireDansSecondes) {
}
