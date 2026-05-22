package com.attus.pessoas.infrastructure.web.dto;

public record LoginResponse(
        String token,
        long expiresInMinutes) {
}
