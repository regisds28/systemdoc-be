package com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception;

import java.util.UUID;

public class DocumentoParaCancelarAssinaturaNaoEncontradoException extends RuntimeException {

    public DocumentoParaCancelarAssinaturaNaoEncontradoException(UUID documentoId) {
        super("Documento não encontrado: " + documentoId);
    }
}
