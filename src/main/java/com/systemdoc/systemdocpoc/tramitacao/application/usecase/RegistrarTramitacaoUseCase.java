package com.systemdoc.systemdocpoc.tramitacao.application.usecase;

import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRegistradaEvent;
import com.systemdoc.systemdocpoc.tramitacao.application.port.in.RegistrarTramitacaoPort;
import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import com.systemdoc.systemdocpoc.tramitacao.domain.Tramitacao;
import com.systemdoc.systemdocpoc.tramitacao.domain.exception.TramitacaoInvalidaException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class RegistrarTramitacaoUseCase implements RegistrarTramitacaoPort {

    private final TramitacaoRepositoryPort tramitacaoRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Tramitacao registrar(Tramitacao tramitacao) {

        if (tramitacaoRepository.verificarTramitacaoPendenteDeAceite(tramitacao.getDocumentoId())) {
            throw new TramitacaoInvalidaException("Documento já possui tramitação pendente.");
        }

        Tramitacao registrada = tramitacaoRepository.registrar(tramitacao);

        eventPublisher.publishEvent(new TramitacaoRegistradaEvent(
                registrada.getDocumentoId(),
                registrada.getUnidadeOrigemId(),
                registrada.getUnidadeDestinoId()));

        return registrada;
    }
}
