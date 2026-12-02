package com.systemdoc.systemdocpoc.documento.domain.exception;

import com.systemdoc.systemdocpoc.documento.domain.DocumentoStatus;

public class DocumentoCancelarAssinaturaNaoPermitidaException extends DocumentoInvalidoException {

    public DocumentoCancelarAssinaturaNaoPermitidaException(DocumentoStatus statusAtual) {
        super("Documento com status %s não pode ter a assinatura cancelada".formatted(statusAtual));
    }
}
