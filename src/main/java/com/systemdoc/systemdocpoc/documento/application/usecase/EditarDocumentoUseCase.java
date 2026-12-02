package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.EditarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class EditarDocumentoUseCase implements EditarDocumentoPort {

    private final BuscarDocumentoPort buscarDocumentoPort;
    private final DocumentoRepositoryPort documentoRepository;

    @Override
    public Documento editar(UUID documentoId, String titulo, String tipo, String conteudo) {
        var documento = buscarDocumentoPort.buscar(documentoId);
        documento.editar(titulo, tipo, conteudo);
        return documentoRepository.registrar(documento);
    }
}
