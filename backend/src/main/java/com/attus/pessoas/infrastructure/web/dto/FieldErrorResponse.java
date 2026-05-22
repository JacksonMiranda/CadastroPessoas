package com.attus.pessoas.infrastructure.web.dto;

public record FieldErrorResponse(
        String field,
        String message) {
}
