package com.systemdoc.systemdocpoc.leitura.api;

import java.util.List;
import java.util.UUID;

public interface DocumentoEnviadoApi {

    List<DocumentoEnviado> listarDocumentosEnviados(UUID unidadeOrigemId);
}
