package com.systemdoc.systemdocpoc.documento.adapter.out.integration;

import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoTramitacaoModulePort;
import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoDocumentoApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class DocumentoTramitacaoModuleAdapter implements DocumentoTramitacaoModulePort {

    private final TramitacaoDocumentoApi tramitacaoDocumentoApi;

    @Override
    public boolean verificarTramitacaoPendenteDeAceite(UUID documentoId) {
        return tramitacaoDocumentoApi.verificarTramitacaoPendenteDeAceite(documentoId);
    }
}
