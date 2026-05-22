package com.attus.pessoas.application.pessoa;

import com.attus.pessoas.application.common.BusinessRuleException;
import com.attus.pessoas.application.common.ConflictException;
import com.attus.pessoas.application.common.LogSanitizer;
import com.attus.pessoas.application.common.ResourceNotFoundException;
import com.attus.pessoas.application.pessoa.dto.EnderecoRequest;
import com.attus.pessoas.application.pessoa.dto.PessoaCreateRequest;
import com.attus.pessoas.application.pessoa.dto.PessoaResponse;
import com.attus.pessoas.application.pessoa.dto.PessoaUpdateRequest;
import com.attus.pessoas.application.pessoa.dto.StatusUpdateRequest;
import com.attus.pessoas.application.pessoa.validation.CpfValidator;
import com.attus.pessoas.application.pessoa.validation.UfValidator;
import com.attus.pessoas.domain.pessoa.Endereco;
import com.attus.pessoas.domain.pessoa.Pessoa;
import com.attus.pessoas.domain.pessoa.PessoaRepository;
import com.attus.pessoas.domain.pessoa.StatusPessoa;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class PessoaService {

    private static final Logger log = LoggerFactory.getLogger(PessoaService.class);

    private final PessoaRepository pessoaRepository;

    public PessoaService(PessoaRepository pessoaRepository) {
        this.pessoaRepository = pessoaRepository;
    }

    @Transactional(readOnly = true)
    public List<PessoaResponse> listar(StatusPessoa status, String q) {
        if (!StringUtils.hasText(q)) {
            return pessoaRepository.buscarPorStatus(status).stream()
                    .map(PessoaResponse::from)
                    .toList();
        }

        String searchTerm = q.trim().toLowerCase(Locale.ROOT);
        return pessoaRepository.buscarComFiltros(status, searchTerm).stream()
                .map(PessoaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PessoaResponse buscarPorId(UUID id) {
        return PessoaResponse.from(buscarEntidade(id));
    }

    @Transactional
    public PessoaResponse criar(PessoaCreateRequest request) {
        String cpf = CpfValidator.normalize(request.cpf());
        log.info("[PessoaService] Creating pessoa cpf={}", LogSanitizer.maskCpf(cpf));
        if (pessoaRepository.existsByCpf(cpf)) {
            log.warn("[PessoaService] Create blocked reason=duplicateCpf cpf={}", LogSanitizer.maskCpf(cpf));
            throw new ConflictException("Ja existe pessoa cadastrada com este CPF");
        }

        List<Endereco> enderecos = montarEnderecos(request.enderecos());
        Pessoa pessoa = new Pessoa(request.nome().trim(), cpf, request.email().trim(), request.dataNascimento());
        pessoa.substituirEnderecos(enderecos);

        try {
            Pessoa saved = pessoaRepository.save(pessoa);
            log.info("[PessoaService] Pessoa created successfully id={}", saved.getId());
            return PessoaResponse.from(saved);
        } catch (DataIntegrityViolationException exception) {
            log.error("[PessoaService] Failed to create pessoa cpf={} reason=dataIntegrity", LogSanitizer.maskCpf(cpf));
            throw new ConflictException("Nao foi possivel salvar a pessoa por conflito de dados");
        }
    }

    @Transactional
    public PessoaResponse atualizar(UUID id, PessoaUpdateRequest request) {
        log.info("[PessoaService] Updating pessoa id={}", id);
        Pessoa pessoa = buscarEntidade(id);
        pessoa.atualizarDados(request.nome().trim(), request.email().trim(), request.dataNascimento());
        pessoa.substituirEnderecos(montarEnderecos(request.enderecos()));
        try {
            Pessoa saved = pessoaRepository.save(pessoa);
            log.info("[PessoaService] Pessoa updated successfully id={}", saved.getId());
            return PessoaResponse.from(saved);
        } catch (DataIntegrityViolationException exception) {
            log.error("[PessoaService] Failed to update pessoa id={} reason=dataIntegrity", id);
            throw new ConflictException("Nao foi possivel atualizar a pessoa por conflito de dados");
        }
    }

    @Transactional
    public PessoaResponse alterarStatus(UUID id, StatusUpdateRequest request) {
        Pessoa pessoa = buscarEntidade(id);
        if (request.status() == StatusPessoa.INATIVO && !StringUtils.hasText(request.motivo())) {
            log.warn("[PessoaService] Failed to update status pessoaId={} reason=missingInactiveReason", id);
            throw new BusinessRuleException("Motivo e obrigatorio para inativar uma pessoa");
        }

        StatusPessoa statusAnterior = pessoa.getStatus();
        pessoa.alterarStatus(request.status());
        Pessoa saved = pessoaRepository.save(pessoa);
        log.info("[PessoaService] Status changed pessoaId={} from={} to={} motivoInformado={}",
                id, statusAnterior, request.status(), StringUtils.hasText(request.motivo()));
        return PessoaResponse.from(saved);
    }

    @Transactional
    public void excluir(UUID id) {
        Pessoa pessoa = buscarEntidade(id);
        if (pessoa.getStatus() == StatusPessoa.ATIVO) {
            log.warn("[PessoaService] Delete blocked pessoaId={} reason=statusAtivo", id);
            throw new BusinessRuleException("Pessoa ativa deve ser inativada antes da exclusao");
        }
        pessoaRepository.delete(pessoa);
        log.info("[PessoaService] Pessoa deleted id={}", id);
    }

    private Pessoa buscarEntidade(UUID id) {
        return pessoaRepository.findWithEnderecosById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pessoa nao encontrada"));
    }

    private List<Endereco> montarEnderecos(List<EnderecoRequest> requests) {
        long totalPrincipais = requests.stream().filter(EnderecoRequest::principal).count();
        if (totalPrincipais != 1) {
            log.warn("[PessoaService] Address validation failed reason=principalCount count={}", totalPrincipais);
            throw new BusinessRuleException("Informe exatamente um endereco principal");
        }

        return requests.stream().map(this::montarEndereco).toList();
    }

    private Endereco montarEndereco(EnderecoRequest request) {
        String uf = request.uf().toUpperCase();
        if (!UfValidator.isValid(uf)) {
            log.warn("[PessoaService] Address validation failed reason=invalidUf uf={}", uf);
            throw new BusinessRuleException("UF invalida");
        }
        return new Endereco(
                request.cep(),
                request.logradouro().trim(),
                request.numero().trim(),
                request.complemento(),
                request.bairro().trim(),
                request.cidade().trim(),
                uf,
                request.principal());
    }
}
