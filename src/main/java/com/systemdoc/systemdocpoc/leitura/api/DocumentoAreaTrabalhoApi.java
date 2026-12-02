package com.systemdoc.systemdocpoc.leitura.api;

import java.util.List;
import java.util.UUID;

public interface DocumentoAreaTrabalhoApi {

    List<DocumentoAreaTrabalho> listarDocumentosAreaTrabalho(UUID unidadeId);
}
