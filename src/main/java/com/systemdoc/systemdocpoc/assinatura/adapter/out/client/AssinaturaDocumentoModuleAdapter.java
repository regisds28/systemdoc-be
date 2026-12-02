package com.systemdoc.systemdocpoc.assinatura.adapter.out.client;

import com.systemdoc.systemdocpoc.assinatura.application.port.out.MarcarDocumentoAssinadoPort;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaInvalidoException;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaApi;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class AssinaturaDocumentoModuleAdapter implements MarcarDocumentoAssinadoPort {

    private final DocumentoAssinaturaApi documentoAssinaturaApi;

    @Override
    public void marcarAssinado(UUID documentoId) {
        try {
            documentoAssinaturaApi.marcarAssinado(documentoId);
        } catch (DocumentoAssinaturaNaoEncontradoException exception) {
            throw new DocumentoParaAssinaturaNaoEncontradoException(documentoId);
        } catch (DocumentoAssinaturaInvalidaException exception) {
            throw new DocumentoParaAssinaturaInvalidoException(exception.getMessage());
        }
    }
}
