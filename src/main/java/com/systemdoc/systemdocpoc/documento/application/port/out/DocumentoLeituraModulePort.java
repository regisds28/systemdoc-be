package com.systemdoc.systemdocpoc.documento.application.port.out;

import com.systemdoc.systemdocpoc.leitura.api.DocumentoAReceber;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoAreaTrabalho;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoArquivado;
import com.systemdoc.systemdocpoc.leitura.api.DocumentoEnviado;

import java.util.List;
import java.util.UUID;

public interface DocumentoLeituraModulePort {

    List<DocumentoAReceber> listarDocumentosAReceber(UUID unidadeDestinoId);

    List<DocumentoAreaTrabalho> listarDocumentosAreaTrabalho(UUID unidadeId);

    List<DocumentoEnviado> listarDocumentosEnviados(UUID unidadeOrigemId);

    List<DocumentoArquivado> listarDocumentosArquivados(UUID unidadeId);

}
