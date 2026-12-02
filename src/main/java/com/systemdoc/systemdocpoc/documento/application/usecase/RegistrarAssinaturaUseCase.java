package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaApi;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaInvalidaException;
import com.systemdoc.systemdocpoc.documento.api.DocumentoAssinaturaNaoEncontradoException;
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
class RegistrarAssinaturaUseCase implements DocumentoAssinaturaApi {

    private final BuscarDocumentoPort buscarDocumentoPort;
    private final DocumentoRepositoryPort documentoRepository;

    @Override
    public void marcarAssinado(UUID documentoId) {
        try {
            Documento documento = buscarDocumentoPort.buscar(documentoId);
            documento.marcarAssinado();
            documentoRepository.registrar(documento);
        } catch (DocumentoNaoEncontradoException exception) {
            throw new DocumentoAssinaturaNaoEncontradoException(documentoId);
        } catch (DocumentoInvalidoException exception) {
            throw new DocumentoAssinaturaInvalidaException(exception.getMessage());
        }
    }
}
