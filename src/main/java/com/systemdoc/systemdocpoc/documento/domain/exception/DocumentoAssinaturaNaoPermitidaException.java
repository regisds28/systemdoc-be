package com.systemdoc.systemdocpoc.documento.domain.exception;

import com.systemdoc.systemdocpoc.documento.domain.DocumentoStatus;

public class DocumentoAssinaturaNaoPermitidaException extends DocumentoInvalidoException {

    public DocumentoAssinaturaNaoPermitidaException(DocumentoStatus statusAtual) {
        super("Documento com status %s não pode ser assinado".formatted(statusAtual));
    }
}
