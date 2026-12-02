package com.systemdoc.systemdocpoc.leitura.api;

import java.util.List;
import java.util.UUID;

public interface DocumentoAReceberApi {

    List<DocumentoAReceber> listarDocumentosAReceber(UUID unidadeDestinoId);
}
