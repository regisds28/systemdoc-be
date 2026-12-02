package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.adapter.in.web.dto.ProtocoloDocumentoRequest;
import com.systemdoc.systemdocpoc.documento.application.port.in.ProtocolarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class ProtocolarDocumentoUseCase implements ProtocolarDocumentoPort {

    private final DocumentoRepositoryPort documentoRepository;

    @Override
    public Documento protocolar(ProtocoloDocumentoRequest request) {
        Documento documento = new Documento(
                request.protocolo(),
                request.titulo(),
                request.tipo(),
                request.conteudo(),
                request.unidadeAtualId()
        );
        return documentoRepository.registrar(documento);
    }
}
