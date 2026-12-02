package com.systemdoc.systemdocpoc.documento.application.usecase;

import com.systemdoc.systemdocpoc.documento.application.port.in.ConsultarDocumentoPort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoLeituraModulePort;
import com.systemdoc.systemdocpoc.documento.application.port.out.DocumentoRepositoryPort;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class ConsultarDocumentoUseCase implements ConsultarDocumentoPort {

    private final DocumentoRepositoryPort documentoRepositoryPort;
    private final DocumentoLeituraModulePort documentoLeituraModulePort;

    @Override
    public List<DocumentoAreaTrabalho> consultarDocumentosAtivosPorUnidade(UUID unidadeId) {
        return documentoLeituraModulePort.listarDocumentosAreaTrabalho(unidadeId);
    }

    @Override
    public List<DocumentoArquivado> consultarDocumentosArquivadosPorUnidade(UUID unidadeId) {
        return documentoLeituraModulePort.listarDocumentosArquivados(unidadeId);
    }

    @Override
    public List<DocumentoAReceber> consultarDocumentosPendentesRecebimentoPorUnidade(UUID unidadeId) {
        return documentoLeituraModulePort.listarDocumentosAReceber(unidadeId);
    }

    @Override
    public List<DocumentoEnviado> consultarDocumentosEnviadosPorUnidade(UUID unidadeId) {
        return documentoLeituraModulePort.listarDocumentosEnviados(unidadeId);
    }
}
