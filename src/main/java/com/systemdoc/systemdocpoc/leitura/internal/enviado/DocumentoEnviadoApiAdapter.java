package com.systemdoc.systemdocpoc.leitura.internal.enviado;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviadoApi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class DocumentoEnviadoApiAdapter implements DocumentoEnviadoApi {

    private final DocumentoEnviadoRepository documentoEnviadoRepository;

    @Override
    public List<DocumentoEnviado> listarDocumentosEnviados(UUID unidadeOrigemId) {
        return documentoEnviadoRepository.buscarPorUnidadeOrigem(unidadeOrigemId);
    }
}
