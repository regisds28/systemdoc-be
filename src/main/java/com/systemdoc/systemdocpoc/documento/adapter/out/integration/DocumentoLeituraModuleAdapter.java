package com.systemdoc.systemdocpoc.documento.adapter.out.integration;

import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoLeituraModulePort;
import com.systemdoc.systemdocpoc.leitura.api.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class DocumentoLeituraModuleAdapter implements DocumentoLeituraModulePort {

    private final DocumentoEnviadoApi documentoEnviadoApi;
    private final DocumentoAreaTrabalhoApi documentoAreaTrabalhoApi;
    private final DocumentoAReceberApi documentoAReceberApi;
    private final DocumentoArquivadoApi documentoArquivadoApi;

    @Override
    public List<DocumentoAReceber> listarDocumentosAReceber(UUID unidadeDestinoId) {
        return documentoAReceberApi.listarDocumentosAReceber(unidadeDestinoId);
    }

    @Override
    public List<DocumentoAreaTrabalho> listarDocumentosAreaTrabalho(UUID unidadeId) {
        return documentoAreaTrabalhoApi.listarDocumentosAreaTrabalho(unidadeId);
    }

    @Override
    public List<DocumentoEnviado> listarDocumentosEnviados(UUID unidadeOrigemId) {
        return documentoEnviadoApi.listarDocumentosEnviados(unidadeOrigemId);
    }

    @Override
    public List<DocumentoArquivado> listarDocumentosArquivados(UUID unidadeId) {
        return documentoArquivadoApi.listarDocumentosArquivados(unidadeId);
    }
}
