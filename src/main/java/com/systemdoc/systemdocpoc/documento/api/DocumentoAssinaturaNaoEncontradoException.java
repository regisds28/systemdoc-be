package com.systemdoc.systemdocpoc.documento.api;

import java.util.UUID;

public class DocumentoAssinaturaNaoEncontradoException extends RuntimeException {

    public DocumentoAssinaturaNaoEncontradoException(UUID documentoId) {
        super("Documento não encontrado: " + documentoId);
    }
}
