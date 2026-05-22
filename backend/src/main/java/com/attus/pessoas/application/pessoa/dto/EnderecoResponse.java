package com.attus.pessoas.application.pessoa.dto;

import com.attus.pessoas.domain.pessoa.Endereco;
import java.util.UUID;

public record EnderecoResponse(
        UUID id,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        boolean principal) {

    public static EnderecoResponse from(Endereco endereco) {
        return new EnderecoResponse(
                endereco.getId(),
                endereco.getCep(),
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCidade(),
                endereco.getUf(),
                endereco.isPrincipal());
    }
}
