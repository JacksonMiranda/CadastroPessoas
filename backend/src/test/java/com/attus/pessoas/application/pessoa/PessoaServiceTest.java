package com.attus.pessoas.application.pessoa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.attus.pessoas.application.common.BusinessRuleException;
import com.attus.pessoas.application.common.ConflictException;
import com.attus.pessoas.application.pessoa.dto.EnderecoRequest;
import com.attus.pessoas.application.pessoa.dto.PessoaCreateRequest;
import com.attus.pessoas.application.pessoa.dto.PessoaUpdateRequest;
import com.attus.pessoas.application.pessoa.dto.StatusUpdateRequest;
import com.attus.pessoas.domain.pessoa.Pessoa;
import com.attus.pessoas.domain.pessoa.PessoaRepository;
import com.attus.pessoas.domain.pessoa.StatusPessoa;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PessoaServiceTest {

    @Mock
    private PessoaRepository pessoaRepository;

    private PessoaService pessoaService;

    @BeforeEach
    void setup() {
        pessoaService = new PessoaService(pessoaRepository);
    }

    @Test
    void deveCriarPessoaComDadosValidos() {
        when(pessoaRepository.existsByCpf("52998224725")).thenReturn(false);
        when(pessoaRepository.save(any(Pessoa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = pessoaService.criar(createRequest("529.982.247-25"));

        assertThat(response.id()).isNotNull();
        assertThat(response.cpf()).isEqualTo("52998224725");
        assertThat(response.status()).isEqualTo(StatusPessoa.ATIVO);
        assertThat(response.enderecos()).hasSize(1);
    }

    @Test
    void deveBloquearCpfDuplicado() {
        when(pessoaRepository.existsByCpf("52998224725")).thenReturn(true);

        assertThatThrownBy(() -> pessoaService.criar(createRequest("52998224725")))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("CPF");
        verify(pessoaRepository, never()).save(any());
    }

    @Test
    void deveExigirExatamenteUmEnderecoPrincipal() {
        var request = new PessoaCreateRequest(
                "Joao Silva",
                "52998224725",
                "joao@example.com",
                LocalDate.of(1991, 1, 10),
                List.of(endereco(false), endereco(false)));

        assertThatThrownBy(() -> pessoaService.criar(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exatamente um endereco principal");
    }

    @Test
    void deveExigirMotivoAoInativarPessoa() {
        UUID id = UUID.randomUUID();
        Pessoa pessoa = pessoaExistente();
        when(pessoaRepository.findWithEnderecosById(id)).thenReturn(Optional.of(pessoa));

        assertThatThrownBy(() -> pessoaService.alterarStatus(id, new StatusUpdateRequest(StatusPessoa.INATIVO, "")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Motivo");
    }

    @Test
    void deveBloquearExclusaoDePessoaAtiva() {
        UUID id = UUID.randomUUID();
        Pessoa pessoa = pessoaExistente();
        when(pessoaRepository.findWithEnderecosById(id)).thenReturn(Optional.of(pessoa));

        assertThatThrownBy(() -> pessoaService.excluir(id))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("inativada");
    }

    @Test
    void deveAtualizarDadosSemAlterarCpf() {
        UUID id = UUID.randomUUID();
        Pessoa pessoa = pessoaExistente();
        when(pessoaRepository.findWithEnderecosById(id)).thenReturn(Optional.of(pessoa));
        when(pessoaRepository.save(any(Pessoa.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = pessoaService.atualizar(id, new PessoaUpdateRequest(
                "Joao Atualizado",
                "joao.atualizado@example.com",
                LocalDate.of(1991, 1, 10),
                List.of(endereco(true))));

        assertThat(response.nome()).isEqualTo("Joao Atualizado");
        assertThat(response.cpf()).isEqualTo("52998224725");
    }

    @Test
    void deveListarPorStatusQuandoBuscaTextualNaoFoiInformada() {
        when(pessoaRepository.buscarPorStatus(StatusPessoa.ATIVO)).thenReturn(List.of());

        var response = pessoaService.listar(StatusPessoa.ATIVO, " ");

        assertThat(response).isEmpty();
        verify(pessoaRepository).buscarPorStatus(StatusPessoa.ATIVO);
        verify(pessoaRepository, never()).buscarComFiltros(any(), any());
    }

    @Test
    void deveNormalizarBuscaTextualAntesDeConsultar() {
        when(pessoaRepository.buscarComFiltros(StatusPessoa.ATIVO, "joao")).thenReturn(List.of());

        var response = pessoaService.listar(StatusPessoa.ATIVO, "  JOAO  ");

        assertThat(response).isEmpty();
        verify(pessoaRepository).buscarComFiltros(eq(StatusPessoa.ATIVO), eq("joao"));
        verify(pessoaRepository, never()).buscarPorStatus(any());
    }

    private PessoaCreateRequest createRequest(String cpf) {
        return new PessoaCreateRequest(
                "Joao Silva",
                cpf,
                "joao@example.com",
                LocalDate.of(1991, 1, 10),
                List.of(endereco(true)));
    }

    private Pessoa pessoaExistente() {
        Pessoa pessoa = new Pessoa("Joao Silva", "52998224725", "joao@example.com", LocalDate.of(1991, 1, 10));
        pessoa.substituirEnderecos(List.of(new com.attus.pessoas.domain.pessoa.Endereco(
                "01001000", "Praca da Se", "100", null, "Se", "Sao Paulo", "SP", true)));
        return pessoa;
    }

    private EnderecoRequest endereco(boolean principal) {
        return new EnderecoRequest("01001000", "Praca da Se", "100", null, "Se", "Sao Paulo", "SP", principal);
    }
}
