package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaApi;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoCancelarAssinaturaNaoEncontradoException;
import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoInvalidoException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class CancelarAssinaturaDocumentoUseCase implements DocumentoCancelarAssinaturaApi {

    private final BuscarDocumentoPort buscarDocumentoPort;
    private final DocumentoRepositoryPort documentoRepository;

    @Override
    public void marcarCancelarAssinatura(UUID documentoId) {
        try {
            Documento documento = buscarDocumentoPort.buscar(documentoId);
            documento.cancelarAssinatura();
            documentoRepository.registrar(documento);
        } catch (DocumentoNaoEncontradoException exception) {
            throw new DocumentoCancelarAssinaturaNaoEncontradoException(documentoId);
        } catch (DocumentoInvalidoException exception) {
            throw new DocumentoCancelarAssinaturaInvalidaException(exception.getMessage());
        }
    }
}
