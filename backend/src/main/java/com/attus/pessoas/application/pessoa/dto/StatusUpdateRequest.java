package com.attus.pessoas.application.pessoa.dto;

import com.attus.pessoas.domain.pessoa.StatusPessoa;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(
        @NotNull StatusPessoa status,
        @Size(max = 240) String motivo) {
}
