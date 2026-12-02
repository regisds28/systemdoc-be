package com.systemdoc.systemdocpoc.assinatura.application.core.usecase;

import com.systemdoc.systemdocpoc.assinatura.application.port.in.CancelarAssinaturaDocumentoPort;
import com.systemdoc.systemdocpoc.assinatura.application.port.out.AssinaturaRepositoryPort;
import com.systemdoc.systemdocpoc.assinatura.application.port.out.MarcarDocumentoCancelarAssinaturaPort;
import com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception.DocumentoParaCancelarAssinaturaInvalidoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
class CancelarAssinaturaUseCase implements CancelarAssinaturaDocumentoPort {

    private final AssinaturaRepositoryPort assinaturaRepository;
    private final MarcarDocumentoCancelarAssinaturaPort marcarDocumentoCancelarAssinaturaPort;

    @Override
    public void cancelarAssinatura(List<UUID> documentoIds) {
        for (UUID documentoId : new LinkedHashSet<>(documentoIds)) {
            boolean assinado = assinaturaRepository.verificarExistencia(documentoId);
            if (assinado) {
                try {
                    marcarDocumentoCancelarAssinaturaPort.marcarCancelarAssinatura(documentoId);
                } catch (DocumentoParaCancelarAssinaturaInvalidoException exception) {
                    if (!assinaturaRepository.verificarExistencia(documentoId)) {
                        continue;
                    }
                    throw exception;
                }
                assinaturaRepository.remover(documentoId);
            }
        }
    }

}
