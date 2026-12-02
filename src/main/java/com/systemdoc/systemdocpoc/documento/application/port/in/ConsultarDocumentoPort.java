package com.systemdoc.systemdocpoc.documento.application.port.in;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;

import java.util.List;
import java.util.UUID;

public interface ConsultarDocumentoPort {

    List<DocumentoAreaTrabalho> consultarDocumentosAtivosPorUnidade(UUID unidadeId);

    List<DocumentoArquivado> consultarDocumentosArquivadosPorUnidade(UUID unidadeId);

    List<DocumentoAReceber> consultarDocumentosPendentesRecebimentoPorUnidade(UUID unidadeId);

    List<DocumentoEnviado> consultarDocumentosEnviadosPorUnidade(UUID unidadeId);
}
