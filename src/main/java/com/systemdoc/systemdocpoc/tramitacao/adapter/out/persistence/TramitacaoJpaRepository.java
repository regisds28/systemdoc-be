package com.systemdoc.systemdocpoc.tramitacao.adapter.out.persistence;

import com.systemdoc.systemdocpoc.tramitacao.domain.StatusTramitacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface TramitacaoJpaRepository extends JpaRepository<TramitacaoEntity, UUID> {

    boolean existsByDocumentoIdAndStatusRecebimento(UUID documentoId, StatusTramitacao statusRecebimento);

    List<TramitacaoEntity> findByUnidadeOrigemId(UUID unidadeOrigemId);
}
