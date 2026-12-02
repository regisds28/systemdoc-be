package com.systemdoc.systemdocpoc.assinatura.application.core.domain.exception;

import java.util.UUID;

public class DocumentoParaAssinaturaNaoEncontradoException extends RuntimeException {

    public DocumentoParaAssinaturaNaoEncontradoException(UUID documentoId) {
        super("Documento não encontrado: " + documentoId);
    }
}
