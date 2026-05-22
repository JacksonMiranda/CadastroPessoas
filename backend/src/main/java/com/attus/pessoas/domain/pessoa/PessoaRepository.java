package com.attus.pessoas.domain.pessoa;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PessoaRepository extends JpaRepository<Pessoa, UUID> {

    boolean existsByCpf(String cpf);

    @EntityGraph(attributePaths = "enderecos")
    Optional<Pessoa> findWithEnderecosById(UUID id);

    @EntityGraph(attributePaths = "enderecos")
    @Query("""
            select distinct p
            from Pessoa p
            where (:status is null or p.status = :status)
            order by p.nome asc
            """)
    List<Pessoa> buscarPorStatus(@Param("status") StatusPessoa status);

    @EntityGraph(attributePaths = "enderecos")
    @Query("""
            select distinct p
            from Pessoa p
            where (:status is null or p.status = :status)
              and (lower(p.nome) like concat('%', :q, '%') or p.cpf like concat('%', :q, '%'))
            order by p.nome asc
            """)
    List<Pessoa> buscarComFiltros(@Param("status") StatusPessoa status, @Param("q") String q);
}
