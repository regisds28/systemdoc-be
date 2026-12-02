package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.application.port.in.ArquivarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoTramitacaoModulePort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class ArquivarDocumentoUseCase implements ArquivarDocumentoPort {

    private final BuscarDocumentoPort buscarDocumentoPort;
    private final DocumentoRepositoryPort documentoRepository;
    private final DocumentoTramitacaoModulePort documentoTramitacaoModulePort;

    @Override
    public void arquivar(UUID documentoId) {
        Documento documento = buscarDocumentoPort.buscar(documentoId);

        boolean possuiTramitacaoPendente = documentoTramitacaoModulePort
                .verificarTramitacaoPendenteDeAceite(documentoId);

        documento.arquivar(possuiTramitacaoPendente);
        documentoRepository.registrar(documento);
    }
}
