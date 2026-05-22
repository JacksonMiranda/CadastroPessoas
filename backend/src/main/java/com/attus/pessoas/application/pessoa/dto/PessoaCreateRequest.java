package com.attus.pessoas.application.pessoa.dto;

import com.attus.pessoas.application.pessoa.validation.ValidCpf;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record PessoaCreateRequest(
        @NotBlank @Size(min = 2, max = 120) String nome,
        @NotBlank @ValidCpf String cpf,
        @NotBlank @Email @Size(max = 120) String email,
        @NotNull @Past LocalDate dataNascimento,
        @NotEmpty List<@Valid EnderecoRequest> enderecos) {
}
