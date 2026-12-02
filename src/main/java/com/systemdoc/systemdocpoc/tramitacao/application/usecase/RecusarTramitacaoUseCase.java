package com.systemdoc.systemdocpoc.tramitacao.application.usecase;

import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRecusadaEvent;
import com.systemdoc.systemdocpoc.tramitacao.application.port.in.RecusarTramitacaoPort;
import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoNaoEncontradaException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class RecusarTramitacaoUseCase implements RecusarTramitacaoPort {

    private final TramitacaoRepositoryPort tramitacaoRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Tramitacao recusar(UUID tramitacaoId, String justificativaRecusa) {
        Tramitacao tramitacao = tramitacaoRepository.buscarPorId(tramitacaoId)
                .orElseThrow(() -> new TramitacaoNaoEncontradaException(tramitacaoId));

        tramitacao.recusar(justificativaRecusa);
        Tramitacao recusada = tramitacaoRepository.registrar(tramitacao);

        eventPublisher.publishEvent(new TramitacaoRecusadaEvent(
                recusada.getDocumentoId(),
                recusada.getUnidadeOrigemId(),
                recusada.getUnidadeDestinoId()));

        return recusada;
    }
}
