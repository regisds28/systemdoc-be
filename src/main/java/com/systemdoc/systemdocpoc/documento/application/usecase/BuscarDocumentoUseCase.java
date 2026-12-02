package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class BuscarDocumentoUseCase implements BuscarDocumentoPort {

    private final DocumentoRepositoryPort documentoRepository;

    @Override
    public Documento buscar(UUID documentoId) {
        return documentoRepository.buscarPorId(documentoId)
                .orElseThrow(() -> new DocumentoNaoEncontradoException(documentoId));
    }
}
