package com.systemdoc.systemdocpoc.assinatura.application.core.usecase;

import com.systemdoc.systemdocpoc.assinatura.application.port.in.AssinarDocumentoPort;
import com.systemdoc.systemdocpoc.assinatura.application.port.out.AssinaturaRepositoryPort;
import com.systemdoc.systemdocpoc.assinatura.application.port.out.MarcarDocumentoAssinadoPort;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.Assinatura;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaAssinaturaInvalidoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class AssinarDocumentoUseCase implements AssinarDocumentoPort {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final MarcarDocumentoAssinadoPort marcarDocumentoAssinadoPort;

    @Override
    public void assinar(List<UUID> documentoIds) {
        for (UUID documentoId : new LinkedHashSet<>(documentoIds)) {
            boolean jaAssinado = assinaturaRepository.verificarExistencia(documentoId);
            if (!jaAssinado) {
                try {
                    marcarDocumentoAssinadoPort.marcarAssinado(documentoId);
                } catch (DocumentoParaAssinaturaInvalidoException exception) {
                    if (assinaturaRepository.verificarExistencia(documentoId)) {
                        continue;
                    }
                    throw exception;
                }
                assinaturaRepository.registrar(new Assinatura(documentoId));
            }
        }
    }

}
