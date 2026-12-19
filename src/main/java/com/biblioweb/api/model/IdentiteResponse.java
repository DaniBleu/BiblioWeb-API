package com.biblioweb.api.model;

import java.util.List;

public record IdentiteResponse(String email, List<String> roles) {
}
