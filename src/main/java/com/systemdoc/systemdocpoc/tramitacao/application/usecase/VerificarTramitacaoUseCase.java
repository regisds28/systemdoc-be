package com.systemdoc.systemdocpoc.tramitacao.application.usecase;

import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoDocumentoApi;
import com.systemdoc.systemdocpoc.tramitacao.application.port.out.TramitacaoRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class VerificarTramitacaoUseCase implements TramitacaoDocumentoApi {

    private final TramitacaoRepositoryPort tramitacaoRepositoryPort;

    @Override
    public boolean verificarTramitacaoPendenteDeAceite(UUID documentoId) {
        return tramitacaoRepositoryPort.verificarTramitacaoPendenteDeAceite(documentoId);
    }
}
