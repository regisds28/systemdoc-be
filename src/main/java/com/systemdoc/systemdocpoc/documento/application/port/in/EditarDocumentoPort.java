package com.systemdoc.systemdocpoc.documento.application.port.in;

import com.systemdoc.systemdocpoc.documento.domain.Documento;

import java.util.UUID;

public interface EditarDocumentoPort {

    Documento editar(UUID documentoId, String titulo, String tipo, String conteudo);
}
