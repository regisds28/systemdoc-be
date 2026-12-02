package com.systemdoc.systemdocpoc.tramitacao.application.port.out;

import com.systemdoc.systemdocpoc.tramitacao.domain.StatusTramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TramitacaoRepositoryPort {

    Tramitacao registrar(Tramitacao tramitacao);

    Optional<Tramitacao> buscarPorId(UUID tramitacaoId);

    List<Tramitacao> buscarTramitacoesPorUnidadeId(UUID unidadeId);

    boolean verificarTramitacaoPendenteDeAceite(UUID documentoId);
}
