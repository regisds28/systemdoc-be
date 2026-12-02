package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.application.port.in.BuscarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.documento.domain.Documento;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoMesmaUnidadeException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoUnidadeDestinoInvalidaException;
import com.systemdoc.systemdocpoc.documento.domain.exception.DocumentoUnidadeOrigemInvalidaException;
import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRecusadaEvent;
import com.systemdoc.systemdocpoc.tramitacao.api.TramitacaoRegistradaEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class RegistrarTramitacaoDocumentoUseCase {

    private final BuscarDocumentoPort buscarDocumentoPort;
    private final DocumentoRepositoryPort documentoRepositoryPort;

    @EventListener
    void onTramitacaoRegistrada(TramitacaoRegistradaEvent event) {
        Documento documento = buscarDocumentoPort.buscar(event.documentoId());
        if (!documento.getUnidadeAtualId().equals(event.unidadeOrigemId())) {
            throw new DocumentoUnidadeOrigemInvalidaException();
        }
        if (event.unidadeOrigemId().equals(event.unidadeDestinoId())) {
            throw new DocumentoMesmaUnidadeException();
        }
        documento.moverParaUnidade(event.unidadeDestinoId());
        documentoRepositoryPort.registrar(documento);
    }

    @EventListener
    void onTramitacaoRecusada(TramitacaoRecusadaEvent event) {
        Documento documento = buscarDocumentoPort.buscar(event.documentoId());
        if (!documento.getUnidadeAtualId().equals(event.unidadeDestinoId())) {
            throw new DocumentoUnidadeDestinoInvalidaException();
        }
        documento.moverParaUnidade(event.unidadeOrigemId());
        documentoRepositoryPort.registrar(documento);
    }
}
