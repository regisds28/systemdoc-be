package com.systemdoc.systemdocpoc.assinatura.adapter.out.client;

import com.systemdoc.systemdocpoc.assinatura.application.port.out.MarcarDocumentoCancelarAssinaturaPort;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaInvalidoException;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaApi;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class CancelarAssinaturaDocumentoModuleAdapter implements MarcarDocumentoCancelarAssinaturaPort {

    private final DocumentoCancelarAssinaturaApi documentoCancelarAssinaturaApi;

    @Override
    public void marcarCancelarAssinatura(UUID documentoId) {
        try {
            documentoCancelarAssinaturaApi.marcarCancelarAssinatura(documentoId);
        } catch (DocumentoCancelarAssinaturaNaoEncontradoException exception) {
            throw new DocumentoParaCancelarAssinaturaNaoEncontradoException(documentoId);
        } catch (DocumentoCancelarAssinaturaInvalidaException exception) {
            throw new DocumentoParaCancelarAssinaturaInvalidoException(exception.getMessage());
        }
    }
}
