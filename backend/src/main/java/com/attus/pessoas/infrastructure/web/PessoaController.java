package com.attus.pessoas.infrastructure.web;

import com.attus.pessoas.application.pessoa.PessoaService;
import com.attus.pessoas.application.pessoa.dto.PessoaCreateRequest;
import com.attus.pessoas.application.pessoa.dto.PessoaResponse;
import com.attus.pessoas.application.pessoa.dto.PessoaUpdateRequest;
import com.attus.pessoas.application.pessoa.dto.StatusUpdateRequest;
import com.attus.pessoas.domain.pessoa.StatusPessoa;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pessoas")
@Tag(name = "Pessoas")
@SecurityRequirement(name = "bearerAuth")
public class PessoaController {

    private final PessoaService pessoaService;

    public PessoaController(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
    }

    @GetMapping
    @Operation(summary = "Lista pessoas com filtros opcionais por status e busca textual")
    public ResponseEntity<List<PessoaResponse>> listar(
            @RequestParam(required = false) StatusPessoa status,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(pessoaService.listar(status, q));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma pessoa por id")
    public ResponseEntity<PessoaResponse> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(pessoaService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma pessoa com pelo menos um endereco")
    public ResponseEntity<PessoaResponse> criar(@Valid @RequestBody PessoaCreateRequest request) {
        PessoaResponse response = pessoaService.criar(request);
        return ResponseEntity.created(URI.create("/api/pessoas/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza dados cadastrais e enderecos de uma pessoa")
    public ResponseEntity<PessoaResponse> atualizar(@PathVariable UUID id,
            @Valid @RequestBody PessoaUpdateRequest request) {
        return ResponseEntity.ok(pessoaService.atualizar(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Altera status da pessoa")
    public ResponseEntity<PessoaResponse> alterarStatus(@PathVariable UUID id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(pessoaService.alterarStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma pessoa inativa")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        pessoaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
