package com.systemdoc.systemdocpoc.documento.domain.exception;

import java.util.UUID;

public class DocumentoNaoEncontradoException extends RuntimeException {

    public DocumentoNaoEncontradoException(UUID documentoId) {
        super("Documento não encontrado: " + documentoId);
    }
}
