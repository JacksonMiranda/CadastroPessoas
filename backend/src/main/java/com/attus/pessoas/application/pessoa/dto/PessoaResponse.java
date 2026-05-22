package com.attus.pessoas.application.pessoa.dto;

import com.attus.pessoas.domain.pessoa.Pessoa;
import com.attus.pessoas.domain.pessoa.StatusPessoa;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PessoaResponse(
        UUID id,
        String nome,
        String cpf,
        String email,
        LocalDate dataNascimento,
        StatusPessoa status,
        List<EnderecoResponse> enderecos,
        Instant criadoEm,
        Instant atualizadoEm) {

    public static PessoaResponse from(Pessoa pessoa) {
        return new PessoaResponse(
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getCpf(),
                pessoa.getEmail(),
                pessoa.getDataNascimento(),
                pessoa.getStatus(),
                pessoa.getEnderecos().stream().map(EnderecoResponse::from).toList(),
                pessoa.getCriadoEm(),
                pessoa.getAtualizadoEm());
    }
}
