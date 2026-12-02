package com.systemdoc.systemdocpoc.documento.api;

import java.util.UUID;

public class DocumentoCancelarAssinaturaNaoEncontradoException extends RuntimeException {

    public DocumentoCancelarAssinaturaNaoEncontradoException(UUID documentoId) {
        super("Documento não encontrado: " + documentoId);
    }
}
